package kr.remind.service;

import static org.assertj.core.api.Assertions.assertThat;

import kr.remind.domain.MemoryType;
import org.junit.jupiter.api.Test;

class QuickInputParserTest {

	private final QuickInputParser parser = new QuickInputParser();

	@Test
	void suggestsContactTypeAndWeekendForFriendCall() {
		QuickInputParser.Suggestion suggestion = parser.parse("이번 주 토요일 저녁에 친구에게 연락하기");

		assertThat(suggestion.type()).isEqualTo(MemoryType.CONTACT);
		assertThat(suggestion.preset()).isEqualTo(RemindPreset.WEEKEND);
	}

	@Test
	void keepsTypeUnknownWhenNoKeywordMatches() {
		QuickInputParser.Suggestion suggestion = parser.parse("그냥 떠오른 생각");

		assertThat(suggestion.type()).isNull();
		assertThat(suggestion.preset()).isNull();
	}

}
