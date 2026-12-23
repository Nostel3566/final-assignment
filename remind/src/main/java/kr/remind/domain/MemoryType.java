package kr.remind.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MemoryType {

	SCHEDULE("일정"),
	CONTACT("연락"),
	MEMORY("추억"),
	ITEM("물건"),
	FEELING("감정");

	private final String label;

}
