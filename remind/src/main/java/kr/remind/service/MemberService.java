package kr.remind.service;

import kr.remind.domain.Member;
import kr.remind.domain.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

	private final MemberRepository members;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public Member signup(String email, String rawPassword, String nickname) {
		String normalized = email.trim().toLowerCase();
		if (members.existsByEmail(normalized)) {
			throw new DuplicateEmailException();
		}
		return members.save(new Member(normalized, passwordEncoder.encode(rawPassword), nickname.trim()));
	}

	public static class DuplicateEmailException extends RuntimeException {
	}

}
