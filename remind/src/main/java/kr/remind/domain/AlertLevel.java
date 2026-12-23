package kr.remind.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlertLevel {

	QUIET("조용히"),
	NORMAL("일반 알림"),
	STRONG("강조 알림"),
	URGENT("긴급 알림");

	private final String label;

	public static AlertLevel defaultFor(MemoryType type) {
		if (type == null) {
			return QUIET;
		}
		return switch (type) {
			case SCHEDULE -> STRONG;
			case CONTACT, ITEM -> NORMAL;
			case MEMORY, FEELING -> QUIET;
		};
	}

	public boolean isFullScreen() {
		return this == STRONG || this == URGENT;
	}

}
