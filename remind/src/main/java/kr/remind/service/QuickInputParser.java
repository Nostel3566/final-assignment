package kr.remind.service;

import kr.remind.domain.MemoryType;
import org.springframework.stereotype.Component;

/**
 * 한 줄 입력에서 유형과 날짜를 키워드로 추천한다. 추천은 저장 전에 사용자가 고칠 수 있다.
 */
@Component
public class QuickInputParser {

	public record Suggestion(MemoryType type, RemindPreset preset) {
	}

	public Suggestion parse(String text) {
		return new Suggestion(suggestType(text), suggestPreset(text));
	}

	private MemoryType suggestType(String text) {
		if (containsAny(text, "연락", "전화", "만나", "문자", "안부")) {
			return MemoryType.CONTACT;
		}
		if (containsAny(text, "일정", "예약", "병원", "제출", "마감", "회의", "약속", "시험")) {
			return MemoryType.SCHEDULE;
		}
		if (containsAny(text, "사진", "여행", "추억")) {
			return MemoryType.MEMORY;
		}
		if (containsAny(text, "빌린", "돌려", "물건", "반납", "택배")) {
			return MemoryType.ITEM;
		}
		if (containsAny(text, "기분", "감정", "고마", "속상", "행복")) {
			return MemoryType.FEELING;
		}
		return null;
	}

	private RemindPreset suggestPreset(String text) {
		if (text.contains("오늘")) {
			return RemindPreset.TODAY_EVENING;
		}
		if (text.contains("내일")) {
			return RemindPreset.TOMORROW_MORNING;
		}
		if (containsAny(text, "주말", "토요일", "일요일")) {
			return RemindPreset.WEEKEND;
		}
		if (containsAny(text, "다음 주", "다음주")) {
			return RemindPreset.NEXT_WEEK;
		}
		return null;
	}

	private boolean containsAny(String text, String... words) {
		for (String word : words) {
			if (text.contains(word)) {
				return true;
			}
		}
		return false;
	}

}
