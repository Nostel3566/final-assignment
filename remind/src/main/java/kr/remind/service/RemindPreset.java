package kr.remind.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RemindPreset {

	TODAY_EVENING("오늘 저녁"),
	TOMORROW_MORNING("내일 아침"),
	WEEKEND("이번 주말"),
	NEXT_WEEK("다음 주"),
	NONE("날짜 없이");

	private final String label;

	public LocalDateTime resolve(LocalDateTime now) {
		return switch (this) {
			case TODAY_EVENING -> now.toLocalDate().atTime(18, 0);
			case TOMORROW_MORNING -> now.toLocalDate().plusDays(1).atTime(9, 0);
			case WEEKEND -> now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)).toLocalDate().atTime(10, 0);
			case NEXT_WEEK -> now.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).toLocalDate().atTime(9, 0);
			case NONE -> null;
		};
	}

}
