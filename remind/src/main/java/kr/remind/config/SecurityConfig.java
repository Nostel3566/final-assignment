package kr.remind.config;

import kr.remind.domain.MemberRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import kr.remind.security.AppUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/signup", "/css/**", "/js/**", "/ws/**", "/error").permitAll()
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				.usernameParameter("email")
				.defaultSuccessUrl("/home", true)
				.failureUrl("/login?error")
				.permitAll())
			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/login?logout")
				.permitAll())
			.exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint()))
			.csrf(csrf -> csrf.ignoringRequestMatchers("/ws/**"));
		return http.build();
	}

	/** API 는 401 을, 화면은 로그인 페이지로 보낸다. */
	private AuthenticationEntryPoint entryPoint() {
		DelegatingAuthenticationEntryPoint entryPoint = new DelegatingAuthenticationEntryPoint(
				new LinkedHashMap<>(Map.of(PathPatternRequestMatcher.withDefaults().matcher("/api/**"),
						new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))));
		entryPoint.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"));
		return entryPoint;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(MemberRepository members) {
		return username -> members.findByEmail(username.trim().toLowerCase())
			.map(AppUserDetails::new)
			.orElseThrow(() -> new UsernameNotFoundException("이메일 또는 비밀번호가 맞지 않아요."));
	}

}
