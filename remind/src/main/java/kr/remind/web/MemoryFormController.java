package kr.remind.web;

import static kr.remind.domain.MemoryStatus.INBOX;

import java.time.Clock;
import java.time.LocalDateTime;
import kr.remind.domain.AlertLevel;
import kr.remind.domain.ExposureMode;
import kr.remind.domain.Memory;
import kr.remind.domain.MemoryType;
import kr.remind.security.AppUserDetails;
import kr.remind.service.MemoryService;
import kr.remind.service.RemindPreset;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/memories")
public class MemoryFormController {

	private static final int MAX_TEXT = 200;

	private final MemoryService memoryService;
	private final Clock clock;

	@PostMapping("/quick")
	public String quick(@AuthenticationPrincipal AppUserDetails user,
			@RequestParam(required = false) String text, RedirectAttributes redirect) {
		if (isBlank(text, MAX_TEXT)) {
			redirect.addFlashAttribute("message", "내용을 입력해 주세요. (200자 이하)");
			return "redirect:/home";
		}
		Memory memory = memoryService.quick(user.getMemberId(), text.trim());
		redirect.addFlashAttribute("message", memory.getStatus() == INBOX
				? "Inbox에 담아 두었어요."
				: "추천한 대로 저장했어요. 맞는지 확인해 주세요.");
		return "redirect:/memories/" + memory.getId();
	}

	@PostMapping("/inbox")
	public String inbox(@AuthenticationPrincipal AppUserDetails user,
			@RequestParam(required = false) String text, RedirectAttributes redirect) {
		if (isBlank(text, MAX_TEXT)) {
			redirect.addFlashAttribute("message", "내용을 입력해 주세요. (200자 이하)");
			return "redirect:/inbox";
		}
		memoryService.inboxAdd(user.getMemberId(), text.trim());
		redirect.addFlashAttribute("message", "Inbox에 담아 두었어요.");
		return "redirect:/inbox";
	}

	@PostMapping("/{id}/organize")
	public String organize(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) MemoryType type,
			@RequestParam(required = false) AlertLevel alertLevel,
			@RequestParam(required = false) String preset,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime remindAt,
			@RequestParam(required = false) String next, RedirectAttributes redirect) {
		memoryService.organize(user.getMemberId(), id, type, alertLevel, resolveRemindAt(preset, remindAt));
		redirect.addFlashAttribute("message", "정리했어요.");
		return Redirects.afterAction(next, id);
	}

	@PostMapping("/{id}/reminder")
	public String reminder(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String preset,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime remindAt,
			RedirectAttributes redirect) {
		LocalDateTime resolved = resolveRemindAt(preset, remindAt);
		memoryService.reschedule(user.getMemberId(), id, resolved);
		redirect.addFlashAttribute("message", resolved == null ? "날짜 없이 저장했어요." : "예약을 저장했어요.");
		return "redirect:/memories/" + id;
	}

	@PostMapping("/{id}/complete")
	public String complete(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String next, RedirectAttributes redirect) {
		memoryService.complete(user.getMemberId(), id);
		redirect.addFlashAttribute("message", "완료했어요.");
		return Redirects.afterAction(next, id);
	}

	@PostMapping("/{id}/snooze")
	public String snooze(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String next, RedirectAttributes redirect) {
		memoryService.snooze(user.getMemberId(), id);
		redirect.addFlashAttribute("message", "나중에 다시 보여 드릴게요.");
		return Redirects.afterAction(next, id);
	}

	@PostMapping("/{id}/hide")
	public String hide(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String next, RedirectAttributes redirect) {
		memoryService.hide(user.getMemberId(), id);
		redirect.addFlashAttribute("message", "다시 보지 않을게요.");
		return Redirects.afterAction(next, id);
	}

	@PostMapping("/{id}/exposure")
	public String exposure(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam ExposureMode mode, RedirectAttributes redirect) {
		memoryService.changeExposure(user.getMemberId(), id, mode);
		redirect.addFlashAttribute("message", "노출 설정을 바꿨어요.");
		return "redirect:/memories/" + id;
	}

	@PostMapping("/{id}/recovery")
	public String recovery(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String actionContent,
			@RequestParam(required = false) String feeling, RedirectAttributes redirect) {
		if (isBlank(actionContent, 300) || (feeling != null && feeling.length() > 500)) {
			redirect.addFlashAttribute("message", "실제로 한 행동을 적어 주세요. (300자 이하)");
			return "redirect:/memories/" + id;
		}
		memoryService.recover(user.getMemberId(), id, actionContent.trim(), feeling);
		redirect.addFlashAttribute("message", "회복 기록을 남겼어요.");
		return "redirect:/memories/" + id;
	}

	private LocalDateTime resolveRemindAt(String preset, LocalDateTime custom) {
		if (custom != null) {
			return custom;
		}
		if (preset == null || preset.isBlank()) {
			return null;
		}
		return RemindPreset.valueOf(preset).resolve(LocalDateTime.now(clock));
	}

	private boolean isBlank(String value, int max) {
		return value == null || value.isBlank() || value.trim().length() > max;
	}

}
