package kr.remind.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import kr.remind.security.AppUserDetails;
import kr.remind.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/contacts")
public class ContactFormController {

	public record ContactForm(
			@NotBlank @Size(max = 40) String name,
			@Size(max = 40) String relationship,
			@NotNull LocalDate lastContactDate,
			@Min(1) @Max(365) int contactCycleDays) {
	}

	private final ContactService contactService;

	@PostMapping
	public String create(@AuthenticationPrincipal AppUserDetails user,
			@Valid @ModelAttribute ContactForm form, BindingResult result, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			redirect.addFlashAttribute("message", "이름, 마지막 연락일, 연락 주기(1~365일)를 확인해 주세요.");
			return "redirect:/contacts";
		}
		contactService.create(user.getMemberId(), form.name(), form.relationship(), form.lastContactDate(),
				form.contactCycleDays());
		redirect.addFlashAttribute("message", "연락처를 등록했어요.");
		return "redirect:/contacts";
	}

	@PostMapping("/{id}/contacted")
	public String contacted(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
			@RequestParam(required = false) String next, RedirectAttributes redirect) {
		contactService.markContacted(user.getMemberId(), id);
		redirect.addFlashAttribute("message", "연락했어요. 마지막 연락일을 오늘로 바꿨어요.");
		return "home".equals(next) ? "redirect:/home" : "redirect:/contacts";
	}

}
