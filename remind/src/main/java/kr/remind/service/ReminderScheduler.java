package kr.remind.service;

import java.time.Clock;
import java.time.LocalDateTime;
import kr.remind.domain.Memory;
import kr.remind.domain.MemoryRepository;
import kr.remind.domain.MemoryStatus;
import kr.remind.domain.MemoryType;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 시간이 된 일정만 골라 해당 사용자에게 WebSocket 으로 알린다. 연락·추억·감정 기록은 여기서 알리지 않는다.
 */
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

	public record AlertMessage(Long memoryId, String title, String alertLevel, String remindAt, boolean fullScreen) {
	}

	private final MemoryRepository memories;
	private final SimpMessagingTemplate messaging;
	private final Clock clock;

	@Scheduled(fixedDelayString = "${app.alert.fixed-delay-ms:30000}")
	@Transactional
	public void dispatchDueSchedules() {
		LocalDateTime now = LocalDateTime.now(clock);
		for (Memory memory : memories.findByTypeAndStatusAndRemindAtLessThanEqualAndAlertedAtIsNull(
				MemoryType.SCHEDULE, MemoryStatus.ACTIVE, now)) {
			memory.markAlerted(now);
			messaging.convertAndSendToUser(memory.getMember().getEmail(), "/queue/alerts",
					new AlertMessage(memory.getId(), memory.getTitle(), memory.getAlertLevel().name(),
							memory.getRemindAt().toString(), memory.getAlertLevel().isFullScreen()));
		}
	}

}
