package kr.remind.web;

import jakarta.validation.Valid;
import kr.remind.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

	public record SignupForm(
			@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email
			@jakarta.validation.constraints.Size(max = 120) String email,
			@jakarta.validation.constraints.NotBlank
			@jakarta.validation.constraints.Size(min = 8, max = 72, message = "비밀번호는 8자 이상이어야 해요.") String password,
			@jakarta.validation.constraints.NotBlank
			@jakarta.validation.constraints.Size(max = 40) String nickname) {
	}

	private final MemberService memberService;

	@GetMapping("/signup")
	public String signupForm(Model model) {
		model.addAttribute("signupForm", new SignupForm("", "", ""));
		return "signup";
	}

	@PostMapping("/signup")
	public String signup(@Valid @ModelAttribute("signupForm") SignupForm form, BindingResult result) {
		if (result.hasErrors()) {
			return "signup";
		}
		try {
			memberService.signup(form.email(), form.password(), form.nickname());
		} catch (MemberService.DuplicateEmailException e) {
			result.rejectValue("email", "duplicate", "이미 가입된 이메일이에요.");
			return "signup";
		}
		return "redirect:/login?signedUp";
	}

}
