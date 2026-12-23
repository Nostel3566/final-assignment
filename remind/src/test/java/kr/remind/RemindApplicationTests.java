package kr.remind;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:remind;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password="
})
@AutoConfigureMockMvc
class RemindApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void anonymousUserIsSentToLoginPage() throws Exception {
		mockMvc.perform(get("/home"))
			.andExpect(redirectedUrl("http://localhost/login"));
	}

	@Test
	void anonymousApiCallGetsUnauthorized() throws Exception {
		mockMvc.perform(get("/api/memories"))
			.andExpect(status().isUnauthorized());
	}

}
