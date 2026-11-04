package com.hankki.app.common.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
public class PageResult<T> {	// 목록 한 쪽의 내용과 페이지 이동에 쓰는 값

	private static final int PAGE_SIZE = 10;	// 한 쪽에 보여 줄 줄 수
	private static final int NAV_SIZE = 5;		// 페이지 이동에 한 번에 보여 줄 번호 수

	private final int page;			// 지금 쪽 (범위를 벗어난 값은 처음이나 마지막 쪽으로 맞춘다)
	private final int totalPages;	// 전체 쪽 수 (글이 없어도 1)
	private final int startRow;		// 이 쪽의 첫 줄 번호 (SQL의 ROWNUM 기준)
	private final int endRow;		// 이 쪽의 마지막 줄 번호
	private final int firstNav;		// 페이지 이동에 보여 줄 첫 번호
	private final int lastNav;		// 페이지 이동에 보여 줄 마지막 번호
	@Setter
	private List<T> list;			// 이 쪽의 내용

	public PageResult(int requestedPage, long totalRows) {
		this.totalPages = Math.max(1, (int) ((totalRows + PAGE_SIZE - 1) / PAGE_SIZE));
		this.page = Math.max(1, Math.min(requestedPage, totalPages));
		this.startRow = (page - 1) * PAGE_SIZE + 1;
		this.endRow = page * PAGE_SIZE;
		this.firstNav = (page - 1) / NAV_SIZE * NAV_SIZE + 1;
		this.lastNav = Math.min(firstNav + NAV_SIZE - 1, totalPages);
	}

}
