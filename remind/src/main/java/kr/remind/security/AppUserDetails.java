package kr.remind.security;

import java.util.List;
import kr.remind.domain.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class AppUserDetails extends User {

	private final Long memberId;
	private final String nickname;

	public AppUserDetails(Member member) {
		super(member.getEmail(), member.getPassword(), authorities());
		this.memberId = member.getId();
		this.nickname = member.getNickname();
	}

	private static List<GrantedAuthority> authorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_USER"));
	}

	public Long getMemberId() {
		return memberId;
	}

	public String getNickname() {
		return nickname;
	}

}
