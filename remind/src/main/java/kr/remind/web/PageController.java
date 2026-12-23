package kr.remind.web;

import java.time.Clock;
import java.time.LocalDate;
import kr.remind.domain.AlertLevel;
import kr.remind.domain.ExposureMode;
import kr.remind.domain.MemoryType;
import kr.remind.security.AppUserDetails;
import kr.remind.service.ContactService;
import kr.remind.service.MemoryService;
import kr.remind.service.RemindPreset;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PageController {

	private final MemoryService memoryService;
	private final ContactService contactService;
	private final Clock clock;

	@GetMapping("/")
	public String root() {
		return "redirect:/home";
	}

	@GetMapping("/home")
	public String home(@AuthenticationPrincipal AppUserDetails user, Model model) {
		Long memberId = user.getMemberId();
		model.addAttribute("active", "home");
		model.addAttribute("today", LocalDate.now(clock));
		model.addAttribute("todaySchedules", memoryService.today(memberId));
		model.addAttribute("overdueContacts", contactService.overdue(memberId));
		model.addAttribute("inboxCount", memoryService.inbox(memberId).size());
		model.addAttribute("discoveries", memoryService.discover(memberId).stream().limit(3).toList());
		return "home";
	}

	@GetMapping("/inbox")
	public String inbox(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("active", "inbox");
		model.addAttribute("items", memoryService.inbox(user.getMemberId()));
		model.addAttribute("types", MemoryType.values());
		model.addAttribute("alertLevels", AlertLevel.values());
		model.addAttribute("presets", RemindPreset.values());
		return "inbox";
	}

	@GetMapping("/memories")
	public String memories(@AuthenticationPrincipal AppUserDetails user,
			@RequestParam(required = false) MemoryType type, Model model) {
		model.addAttribute("active", "memories");
		model.addAttribute("items", memoryService.list(user.getMemberId()).stream()
			.filter(m -> type == null || m.getType() == type)
			.toList());
		model.addAttribute("types", MemoryType.values());
		model.addAttribute("selectedType", type);
		return "memories";
	}

	@GetMapping("/memories/{id}")
	public String memory(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id, Model model) {
		Long memberId = user.getMemberId();
		model.addAttribute("active", "memories");
		model.addAttribute("memory", memoryService.view(memberId, id));
		model.addAttribute("logs", memoryService.recoveryLogs(memberId, id));
		model.addAttribute("types", MemoryType.values());
		model.addAttribute("alertLevels", AlertLevel.values());
		model.addAttribute("exposureModes", ExposureMode.values());
		model.addAttribute("presets", RemindPreset.values());
		return "memory";
	}

	@GetMapping("/contacts")
	public String contacts(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("active", "contacts");
		model.addAttribute("contacts", contactService.list(user.getMemberId()));
		model.addAttribute("today", LocalDate.now(clock));
		return "contacts";
	}

	@GetMapping("/discovered")
	public String discovered(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("active", "discovered");
		model.addAttribute("discoveries", memoryService.discover(user.getMemberId()));
		model.addAttribute("overdueContacts", contactService.overdue(user.getMemberId()));
		model.addAttribute("today", LocalDate.now(clock));
		return "discovered";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

}
