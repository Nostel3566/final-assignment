package kr.remind.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExposureMode {

	SOMETIMES("가끔 추천"),
	SPECIAL_DAY("특별한 날에만"),
	ON_DEMAND("직접 열 때만 보기"),
	NEVER("다시 추천하지 않기");

	private final String label;

}
