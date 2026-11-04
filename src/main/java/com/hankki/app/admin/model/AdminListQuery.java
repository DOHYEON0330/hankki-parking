package com.hankki.app.admin.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//목록 공통: 페이지 번호와 한 페이지 개수. 개수는 화면이 고르는 20 · 50만 허용
@Getter
@Setter
@ToString
public class AdminListQuery {

	private int page = 1;
	private int size = 20;

	public void normalizePage() {
		page = Math.max(1, page);
		size = size == 50 ? 50 : 20;
	}

	public long getOffset() {
		return (long) (page - 1) * size;
	}

	public int totalPages(long total) {
		return (int) Math.max(1, (total + size - 1) / size);
	}

	//날짜 칸: 비면 null, 형식이 틀리면 400 (SQL의 TO_DATE까지 보내지 않음)
	protected static String normalizeDate(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(value.trim()).toString();
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("날짜 형식이 올바르지 않습니다.");
		}
	}

}
