package kr.remind.service;

import static kr.remind.domain.MemoryStatus.ACTIVE;
import static kr.remind.domain.MemoryStatus.HIDDEN;
import static kr.remind.domain.MemoryStatus.INBOX;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import kr.remind.domain.AlertLevel;
import kr.remind.domain.ExposureMode;
import kr.remind.domain.Member;
import kr.remind.domain.MemberRepository;
import kr.remind.domain.Memory;
import kr.remind.domain.MemoryRepository;
import kr.remind.domain.MemoryType;
import kr.remind.domain.RecoveryLog;
import kr.remind.domain.RecoveryLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemoryService {

	public record Discovery(Long memoryId, String title, String reason) {
	}

	private final MemoryRepository memories;
	private final MemberRepository members;
	private final RecoveryLogRepository recoveryLogs;
	private final QuickInputParser parser;
	private final Clock clock;

	public List<Memory> list(Long memberId) {
		return memories.findByMemberIdAndStatusNotOrderByCreatedAtDesc(memberId, HIDDEN);
	}

	public List<Memory> inbox(Long memberId) {
		return memories.findByMemberIdAndStatusOrderByCreatedAtDesc(memberId, INBOX);
	}

	public List<Memory> today(Long memberId) {
		LocalDate today = LocalDate.now(clock);
		return memories.findByMemberIdAndTypeAndStatusAndRemindAtBetweenOrderByRemindAtAsc(memberId,
				MemoryType.SCHEDULE, ACTIVE, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
	}

	public Memory get(Long memberId, Long id) {
		return findOwned(memberId, id);
	}

	@Transactional
	public Memory quick(Long memberId, String text) {
		QuickInputParser.Suggestion suggestion = parser.parse(text);
		LocalDateTime now = now();
		boolean organized = suggestion.type() != null || suggestion.preset() != null;
		LocalDateTime remindAt = suggestion.preset() == null ? null : suggestion.preset().resolve(now);
		Memory memory = Memory.create(memberOf(memberId), text, text, suggestion.type(),
				organized ? ACTIVE : INBOX, remindAt);
		return memories.save(memory);
	}

	@Transactional
	public Memory inboxAdd(Long memberId, String text) {
		return memories.save(Memory.create(memberOf(memberId), text, text, null, INBOX, null));
	}

	@Transactional
	public Memory view(Long memberId, Long id) {
		Memory memory = findOwned(memberId, id);
		memory.markViewed(now());
		return memory;
	}

	@Transactional
	public void organize(Long memberId, Long id, MemoryType type, AlertLevel alertLevel, LocalDateTime remindAt) {
		findOwned(memberId, id).organize(type, alertLevel, remindAt);
	}

	@Transactional
	public void reschedule(Long memberId, Long id, LocalDateTime remindAt) {
		findOwned(memberId, id).reschedule(remindAt);
	}

	/** 일정은 10분 뒤에 다시 알리고, 그 밖의 기록은 7일 동안 추천에서 뺀다. */
	@Transactional
	public void snooze(Long memberId, Long id) {
		Memory memory = findOwned(memberId, id);
		LocalDateTime now = now();
		if (memory.getType() == MemoryType.SCHEDULE) {
			memory.postpone(now.plusMinutes(10));
		} else {
			memory.snoozeUntil(now.plusDays(7));
		}
	}

	@Transactional
	public void complete(Long memberId, Long id) {
		findOwned(memberId, id).complete(now());
	}

	@Transactional
	public void hide(Long memberId, Long id) {
		findOwned(memberId, id).hide();
	}

	@Transactional
	public void changeExposure(Long memberId, Long id, ExposureMode mode) {
		findOwned(memberId, id).changeExposure(mode);
	}

	/** 회복 기록은 잊고 있던 일을 실제로 처리한 흔적이라서 기록과 함께 완료로 바꾼다. */
	@Transactional
	public RecoveryLog recover(Long memberId, Long id, String actionContent, String feeling) {
		Memory memory = findOwned(memberId, id);
		LocalDateTime now = now();
		memory.complete(now);
		return recoveryLogs.save(new RecoveryLog(memory, now, actionContent, feeling));
	}

	public List<RecoveryLog> recoveryLogs(Long memberId, Long id) {
		findOwned(memberId, id);
		return recoveryLogs.findByMemoryIdOrderByRecoveredAtDesc(id);
	}

	/** 발견은 자동으로 하고, 추억은 노출 설정에 따라서만 보여 준다. */
	public List<Discovery> discover(Long memberId) {
		LocalDateTime now = now();
		LocalDate today = now.toLocalDate();
		List<Discovery> found = new ArrayList<>();
		for (Memory memory : memories.findByMemberIdAndStatusInOrderByCreatedAtDesc(memberId,
				List.of(INBOX, ACTIVE))) {
			if (memory.getSnoozedUntil() != null && memory.getSnoozedUntil().isAfter(now)) {
				continue;
			}
			if (memory.getStatus() == INBOX && memory.getCreatedAt().isBefore(now.minusDays(3))) {
				found.add(new Discovery(memory.getId(), memory.getTitle(), "3일 넘게 정리하지 않은 기록"));
			} else if (memory.getType() == MemoryType.SCHEDULE && memory.getRemindAt() != null
					&& memory.getRemindAt().isBefore(now)) {
				found.add(new Discovery(memory.getId(), memory.getTitle(), "지나간 일정이에요"));
			} else if (memory.getDismissedCount() >= 3) {
				found.add(new Discovery(memory.getId(), memory.getTitle(), "여러 번 미룬 기록"));
			} else if (memory.getType() == MemoryType.MEMORY && isRecommendableMemory(memory, now, today)) {
				found.add(new Discovery(memory.getId(), memory.getTitle(), "잠시 꺼내볼 만한 추억"));
			}
		}
		return found;
	}

	private boolean isRecommendableMemory(Memory memory, LocalDateTime now, LocalDate today) {
		return switch (memory.getExposureMode()) {
			case NEVER, ON_DEMAND -> false;
			case SPECIAL_DAY -> memory.getCreatedAt().toLocalDate().getMonthValue() == today.getMonthValue()
					&& memory.getCreatedAt().toLocalDate().getDayOfMonth() == today.getDayOfMonth()
					&& memory.getCreatedAt().isBefore(now.minusDays(1));
			case SOMETIMES -> memory.getCreatedAt().isBefore(now.minusDays(30))
					&& (memory.getLastViewedAt() == null || memory.getLastViewedAt().isBefore(now.minusDays(30)));
		};
	}

	private Memory findOwned(Long memberId, Long id) {
		return memories.findByIdAndMemberId(id, memberId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "기록을 찾을 수 없어요."));
	}

	private Member memberOf(Long memberId) {
		return members.getReferenceById(memberId);
	}

	private LocalDateTime now() {
		return LocalDateTime.now(clock);
	}

}
