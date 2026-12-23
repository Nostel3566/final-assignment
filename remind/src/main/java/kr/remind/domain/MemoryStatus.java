package kr.remind.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MemoryStatus {

	INBOX("정리 전"),
	ACTIVE("정리됨"),
	COMPLETED("완료"),
	HIDDEN("숨김");

	private final String label;

}
