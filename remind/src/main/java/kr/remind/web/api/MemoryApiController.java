package kr.remind.web.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import kr.remind.domain.ExposureMode;
import kr.remind.domain.Memory;
import kr.remind.domain.RecoveryLog;
import kr.remind.security.AppUserDetails;
import kr.remind.service.MemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/memories")
public class MemoryApiController {

	public record TextRequest(@NotBlank @Size(max = 200) String text) {
	}

	public record ReminderRequest(LocalDateTime remindAt) {
	}

	public record ExposureRequest(@NotNull ExposureMode mode) {
	}

	public record RecoveryRequest(@NotBlank @Size(max = 300) String actionContent, @Size(max = 500) String feeling) {
	}

	public record MemoryResponse(Long id, String title, String type, String status, String alertLevel,
			String exposureMode, LocalDateTime remindAt, LocalDateTime createdAt) {

		static MemoryResponse from(Memory m) {
			return new MemoryResponse(m.getId(), m.getTitle(), m.getType() == null ? null : m.getType().name(),
					m.getStatus().name(), m.getAlertLevel().name(), m.getExposureMode().name(), m.getRemindAt(),
					m.getCreatedAt());
		}
	}

	public record DiscoveryResponse(Long memoryId, String title, String reason) {
	}

	public record RecoveryResponse(Long id, LocalDateTime recoveredAt, String actionContent, String feeling) {

		static RecoveryResponse from(RecoveryLog log) {
			return new RecoveryResponse(log.getId(), log.getRecoveredAt(), log.getActionContent(), log.getFeeling());
		}
	}

	private final MemoryService memoryService;

	@PostMapping("/quick")
	@ResponseStatus(HttpStatus.CREATED)
	public MemoryResponse quick(@AuthenticationPrincipal AppUserDetails user, @Valid @RequestBody TextRequest request) {
		return MemoryResponse.from(memoryService.quick(user.getMemberId(), request.text().trim()));
	}

	@PostMapping("/inbox")
	@ResponseStatus(HttpStatus.CREATED)
	public MemoryResponse inbox(@AuthenticationPrincipal AppUserDetails user, @Valid @RequestBody TextRequest request) {
		return MemoryResponse.from(memoryService.inboxAdd(user.getMemberId(), request.text().trim()));
	}

	@GetMapping
	public List<MemoryResponse> list(@AuthenticationPrincipal AppUserDetails user) {
		return memoryService.list(user.getMemberId()).stream().map(MemoryResponse::from).toList();
	}

	@GetMapping("/today")
	public List<MemoryResponse> today(@AuthenticationPrincipal AppUserDetails user) {
		return memoryService.today(user.getMemberId()).stream().map(MemoryResponse::from).toList();
	}

	@GetMapping("/discovered")
	public List<DiscoveryResponse> discovered(@AuthenticationPrincipal AppUserDetails user) {
		return memoryService.discover(user.getMemberId()).stream()
			.map(d -> new DiscoveryResponse(d.memoryId(), d.title(), d.reason()))
			.toList();
	}

	@PatchMapping("/{id}/reminder")
	public MemoryResponse reminder(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestBody ReminderRequest request) {
		memoryService.reschedule(user.getMemberId(), id, request.remindAt());
		return MemoryResponse.from(memoryService.get(user.getMemberId(), id));
	}

	@PatchMapping("/{id}/complete")
	public MemoryResponse complete(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
		memoryService.complete(user.getMemberId(), id);
		return MemoryResponse.from(memoryService.get(user.getMemberId(), id));
	}

	@PatchMapping("/{id}/snooze")
	public MemoryResponse snooze(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
		memoryService.snooze(user.getMemberId(), id);
		return MemoryResponse.from(memoryService.get(user.getMemberId(), id));
	}

	@PatchMapping("/{id}/hide")
	public MemoryResponse hide(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
		memoryService.hide(user.getMemberId(), id);
		return MemoryResponse.from(memoryService.get(user.getMemberId(), id));
	}

	@PatchMapping("/{id}/exposure")
	public MemoryResponse exposure(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@Valid @RequestBody ExposureRequest request) {
		memoryService.changeExposure(user.getMemberId(), id, request.mode());
		return MemoryResponse.from(memoryService.get(user.getMemberId(), id));
	}

	@PostMapping("/{id}/recovery-logs")
	@ResponseStatus(HttpStatus.CREATED)
	public RecoveryResponse recovery(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@Valid @RequestBody RecoveryRequest request) {
		return RecoveryResponse.from(
				memoryService.recover(user.getMemberId(), id, request.actionContent().trim(), request.feeling()));
	}

}
