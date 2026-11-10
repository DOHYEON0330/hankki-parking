package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hankki.app.facility.model.FacilityOpenAt;
import com.hankki.app.restaurant.mapper.RestaurantInfoMapper;
import com.hankki.app.restaurant.mapper.RestaurantNewsMapper;
import com.hankki.app.restaurant.mapper.RestaurantReviewMapper;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantInfoDto;
import com.hankki.app.restaurant.model.RestaurantInfoForm;
import com.hankki.app.restaurant.model.RestaurantNewsDto;
import com.hankki.app.restaurant.model.RestaurantNewsForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantReviewDto;
import com.hankki.app.restaurant.model.RestaurantReviewRequestDto;
import com.hankki.app.restaurant.model.RestaurantReviewStatsDto;
import com.hankki.app.restaurant.model.RestaurantServiceDto;
import com.hankki.app.restaurant.service.RestaurantHomeService;
import com.hankki.app.restaurant.service.RestaurantInfoService;
import com.hankki.app.restaurant.service.RestaurantNewsService;
import com.hankki.app.restaurant.service.RestaurantReviewService;

class RestaurantOwnerServicesTest {

	RestaurantOwnerDto owner;

	@BeforeEach void setUp() {
		owner = new RestaurantOwnerDto();
		owner.setMemberId(100L); owner.setBusinessManagerId(7L); owner.setFacilityId(5002L); owner.setRestaurantId(7002L);
	}

	/* ---------- 식당 정보 ---------- */

	static class InfoFake implements RestaurantInfoMapper {
		List<RestaurantHoursDto> saved = new ArrayList<>();
		List<String> calls = new ArrayList<>();
		public RestaurantInfoDto findInfo(Long facilityId, Long restaurantId) { return new RestaurantInfoDto(); }
		public List<RestaurantHoursDto> findHours(Long facilityId) { return new ArrayList<>(saved); }
		public List<RestaurantServiceDto> findServices(Long restaurantId) { return List.of(); }
		public Long lockFacility(Long facilityId) { calls.add("lock"); return facilityId; }
		public int updateFacility(Long f, String name, String phone, String status, Long m) { calls.add("facility:" + name + ":" + phone + ":" + status); return 1; }
		public int updateDetail(Long r, String food, String intro, String parking, Long m) { calls.add("detail:" + food); return 1; }
		public int updateHours(Long f, RestaurantHoursDto row, Long m) { calls.add("update:" + row.getDayType() + ":" + row.getMode()); return 1; }
		public int insertHours(Long f, RestaurantHoursDto row, Long m) { calls.add("insert:" + row.getDayType() + ":" + row.getMode()); return 1; }
		List<Long> usable = List.of(1L, 2L, 3L);
		Map<Long, Boolean> selections = new java.util.TreeMap<>();
		public List<Long> lockServices() { calls.add("lockServices"); return usable; }
		public List<RestaurantServiceDto> findSelections(Long r) {
			List<RestaurantServiceDto> rows = new ArrayList<>();
			selections.forEach((id, on) -> { RestaurantServiceDto d = new RestaurantServiceDto(); d.setServiceId(id); d.setSelected(on); rows.add(d); });
			return rows;
		}
		public int updateSelection(Long r, Long id, String flag, Long m) { calls.add("svc:" + id + ":" + flag); selections.put(id, "Y".equals(flag)); return 1; }
		public int insertSelection(Long r, Long id, Long m) { calls.add("svc:" + id + ":new"); selections.put(id, true); return 1; }
		List<com.hankki.app.restaurant.model.RestaurantHolidayDto> holidays = new ArrayList<>();
		public List<com.hankki.app.restaurant.model.RestaurantHolidayDto> findHolidays(Long f) { return holidays; }
		public int insertHoliday(Long f, String day, String why, Long m) { calls.add("hol:" + day + ":" + why); return 1; }
		public int updateHolidayNote(Long f, Long id, String why, Long m) { calls.add("hol:" + id + ":note:" + why); return 1; }
		public int removeHoliday(Long f, Long id, Long m) { calls.add("hol:" + id + ":off"); return 1; }
	}

	static RestaurantInfoForm.Hours hours(String day, String mode, String open, String close) {
		RestaurantInfoForm.Hours h = new RestaurantInfoForm.Hours();
		h.setDayType(day); h.setMode(mode); h.setOpen(open); h.setClose(close);
		return h;
	}

	static RestaurantInfoForm info(String name, String phone, String status) {
		RestaurantInfoForm f = new RestaurantInfoForm();
		f.setFacilityName(name); f.setPhone(phone); f.setOperationStatus(status);
		return f;
	}

	@Test void hoursAreFilledInDayOrderAndSavedOnlyWhenMeaningful() {
		InfoFake fake = new InfoFake();
		RestaurantHoursDto mon = RestaurantHoursDto.empty("MON"); mon.setStartTime("09:00"); mon.setEndTime("18:00");
		fake.saved.add(mon);
		RestaurantInfoService service = new RestaurantInfoService(fake);
		List<RestaurantHoursDto> rows = service.hours(owner);
		assertEquals(8, rows.size());
		assertEquals("MON", rows.get(0).getDayType());
		assertEquals("HOLIDAY", rows.get(7).getDayType());
		assertEquals("NONE", rows.get(1).getMode());

		RestaurantInfoForm form = info("  한끼 식당 ", "02-465-0024", "OPEN");
		form.getHours().add(hours("MON", "OPEN", "11:30", "22:00"));
		form.getHours().add(hours("TUE", "NONE", "", ""));	// 없던 요일 + 정보 없음 → 새 줄 만들지 않음
		form.getHours().add(hours("WED", "CLOSED", "", ""));	// 없던 요일 + 휴무 → 새 줄
		service.save(owner, form);
		assertEquals(List.of("lock", "facility:한끼 식당:02-465-0024:OPEN", "detail:null", "update:MON:OPEN", "insert:WED:CLOSED"), fake.calls);
	}

	@Test void hoursConversionHandlesMidnightAllDayAndBadInput() {
		RestaurantHoursDto night = callHours(hours("FRI", "OPEN", "18:00", "02:00")).get(0);
		assertEquals(1, night.getEndDayOffset());
		assertEquals("N", night.getClosedFlag());
		RestaurantHoursDto allDay = callHours(hours("SAT", "ALLDAY", "", "")).get(0);
		assertEquals("Y", allDay.getAllDayFlag());
		assertNull(allDay.getStartTime());
		assertThrows(IllegalArgumentException.class, () -> callHours(hours("MON", "OPEN", "09:00", "")));
		assertThrows(IllegalArgumentException.class, () -> callHours(hours("MON", "OPEN", "25:00", "26:00")));
		assertThrows(IllegalArgumentException.class, () -> callHours(hours("MON", "OPEN", "09:00", "09:00")));
		assertThrows(IllegalArgumentException.class, () -> callHours(hours("XYZ", "CLOSED", "", "")));
		assertThrows(IllegalArgumentException.class, () -> callHours(hours("MON", "CLOSED", "", ""), hours("MON", "OPEN", "09:00", "10:00")));
	}

	@SuppressWarnings("unchecked")
	private static List<RestaurantHoursDto> callHours(RestaurantInfoForm.Hours... rows) {	// 서비스 안의 요일 변환(hoursOf)만 시험
		try {
			java.lang.reflect.Method m = RestaurantInfoService.class.getDeclaredMethod("hoursOf", List.class);
			m.setAccessible(true);
			return (List<RestaurantHoursDto>) m.invoke(null, List.of(rows));
		} catch (java.lang.reflect.InvocationTargetException e) {
			if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
			throw new IllegalStateException(e);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static RestaurantInfoForm.Special special(String from, String to, String why) {
		RestaurantInfoForm.Special s = new RestaurantInfoForm.Special();
		s.setFrom(from); s.setTo(to); s.setWhy(why);
		return s;
	}

	static com.hankki.app.restaurant.model.RestaurantHolidayDto holiday(long id, String day, String why) {
		com.hankki.app.restaurant.model.RestaurantHolidayDto h = new com.hankki.app.restaurant.model.RestaurantHolidayDto();
		h.setHoursExceptionId(id); h.setApplyDay(day); h.setNoticeText(why);
		return h;
	}

	@Test void specialHolidaysExpandToDaysAndRejectBadRanges() {
		java.time.LocalDate today = java.time.LocalDate.of(2026, 11, 10);
		Map<String, String> days = RestaurantInfoService.holidaysOf(List.of(special("2026-11-17", "", "내부 수리"), special("2026-12-30", "2027-01-01", " ")), today);
		assertEquals(List.of("2026-11-17", "2026-12-30", "2026-12-31", "2027-01-01"), new ArrayList<>(days.keySet()), "하루면 종료일을 비워도 되고, 해를 넘겨도 날짜마다 한 줄");
		assertEquals("내부 수리", days.get("2026-11-17"));
		assertNull(days.get("2026-12-31"), "사유가 비면 null (화면에는 '특별 휴무')");
		assertTrue(RestaurantInfoService.holidaysOf(List.of(special("2026-11-10", "2026-11-10", "")), today).containsKey("2026-11-10"), "오늘은 등록할 수 있다");

		String[][] bad = { { "2026-11-09", "" }, { "2026-11-20", "2026-11-19" }, { "2027-11-11", "" }, { "2026-11-11", "2026-12-12" }, { "11/20", "" } };
		for (String[] b : bad)
			assertThrows(IllegalArgumentException.class, () -> RestaurantInfoService.holidaysOf(List.of(special(b[0], b[1], "")), today), String.join("~", b));
		assertThrows(IllegalArgumentException.class, () -> RestaurantInfoService.holidaysOf(
				List.of(special("2026-11-20", "2026-11-22", ""), special("2026-11-22", "", "")), today), "겹치는 날짜");
		assertThrows(IllegalArgumentException.class, () -> RestaurantInfoService.holidaysOf(List.of(special("2026-11-20", "", "가".repeat(21))), today));
	}

	@Test void specialHolidaysSaveOnlyWhatChangedAndShowAsRanges() {
		InfoFake fake = new InfoFake();
		String d1 = java.time.LocalDate.now().plusDays(3).toString(), d2 = java.time.LocalDate.now().plusDays(4).toString(),
				d3 = java.time.LocalDate.now().plusDays(10).toString();
		fake.holidays.add(holiday(1, d1, "공사"));
		fake.holidays.add(holiday(2, d2, "공사"));
		fake.holidays.add(holiday(3, d3, null));
		RestaurantInfoService service = new RestaurantInfoService(fake);
		assertEquals(List.of(Map.of("from", d1, "to", d2, "why", "공사"), Map.of("from", d3, "to", d3, "why", "")), service.holidays(owner),
				"이어진 날짜에 사유가 같으면 한 줄");

		RestaurantInfoForm form = info("한끼 식당", null, "OPEN");
		form.setSpecialsShown(true);
		String d5 = java.time.LocalDate.now().plusDays(5).toString();
		form.setSpecials(List.of(special(d1, d1, "공사"), special(d3, "", "명절"), special(d5, "", "")));	// d2 빼기 · d3 사유 바꾸기 · d5 추가
		service.save(owner, form);
		assertEquals(List.of("hol:2:off", "hol:3:note:명절", "hol:" + d5 + ":null"),
				fake.calls.stream().filter(c -> c.startsWith("hol:")).collect(java.util.stream.Collectors.toList()));

		fake.calls.clear();
		service.save(owner, info("한끼 식당", null, "OPEN"));	// 휴무일 칸이 없던 요청은 건드리지 않는다
		assertFalse(fake.calls.stream().anyMatch(c -> c.startsWith("hol:")));
	}

	@Test void facilityConditionsTurnOnAndOffOnlyWhatChanged() {
		InfoFake fake = new InfoFake();
		fake.selections.put(1L, true);	// 켜져 있음
		fake.selections.put(2L, false);	// 예전에 껐음
		RestaurantInfoService service = new RestaurantInfoService(fake);

		RestaurantInfoForm form = info("한끼 식당", null, "OPEN");
		form.setServicesShown(true);
		form.setServices(List.of(2L, 3L));	// 1 끄기 · 2 다시 켜기 · 3 새로 켜기
		service.save(owner, form);
		assertEquals(Map.of(1L, false, 2L, true, 3L, true), fake.selections);
		assertTrue(fake.calls.containsAll(List.of("svc:1:N", "svc:2:Y", "svc:3:new")));

		fake.calls.clear();
		service.save(owner, form);
		assertFalse(fake.calls.stream().anyMatch(c -> c.startsWith("svc:")), "바뀐 것이 없으면 쓰지 않는다");

		form.setServices(new ArrayList<>());	// 모두 빼기
		service.save(owner, form);
		assertEquals(Map.of(1L, false, 2L, false, 3L, false), fake.selections);

		RestaurantInfoForm noSection = info("한끼 식당", null, "OPEN");	// 조건 칸이 없던 요청은 조건을 건드리지 않는다
		fake.calls.clear();
		service.save(owner, noSection);
		assertFalse(fake.calls.contains("lockServices"));

		RestaurantInfoForm unknown = info("한끼 식당", null, "OPEN");
		unknown.setServicesShown(true);
		unknown.setServices(List.of(99L));
		assertThrows(IllegalArgumentException.class, () -> service.save(owner, unknown), "없는 조건 번호는 거절");
	}

	@Test void infoRejectsBadValuesBeforeLocking() {
		InfoFake fake = new InfoFake();
		RestaurantInfoService service = new RestaurantInfoService(fake);
		assertThrows(IllegalArgumentException.class, () -> service.save(owner, info(" ", null, "OPEN")));
		assertThrows(IllegalArgumentException.class, () -> service.save(owner, info("a", "전화번호", "OPEN")));
		assertThrows(IllegalArgumentException.class, () -> service.save(owner, info("a", null, "DELETED")));
		RestaurantInfoForm longIntro = info("a", null, "OPEN"); longIntro.setIntroText("가".repeat(334));
		assertThrows(IllegalArgumentException.class, () -> service.save(owner, longIntro));
		assertTrue(fake.calls.isEmpty(), "검증에 실패하면 DB를 잠그지도 않는다");
	}

	@Test void todayHoursUsesTheWeekday() {
		RestaurantHoursDto sun = RestaurantHoursDto.empty("SUN"); sun.setClosedFlag("Y");
		assertEquals("오늘 휴무", RestaurantHomeService.todayHours(List.of(sun), LocalDate.of(2026, 11, 8)));
		assertEquals("오늘 운영시간 정보 없음", RestaurantHomeService.todayHours(List.of(sun), LocalDate.of(2026, 11, 9)));
		assertEquals("오늘 운영시간 정보 없음", RestaurantHomeService.todayHours(List.of(RestaurantHoursDto.empty("MON")), LocalDate.of(2026, 11, 9)), "빈 줄도 같은 안내");
	}

	private static RestaurantHoursDto row(String day, String start, String end, int offset) {
		RestaurantHoursDto h = RestaurantHoursDto.empty(day);
		h.setStartTime(start); h.setEndTime(end); h.setEndDayOffset(offset); h.setClosedFlag("N");
		return h;
	}

	private static FacilityOpenAt at(int hour, int minute) {	// 2026-11-09 월요일
		return new FacilityOpenAt(LocalDateTime.of(2026, 11, 9, hour, minute));
	}

	@Test void openNowFollowsTheMapRule() {
		List<RestaurantHoursDto> mon = List.of(row("MON", "11:00", "21:00", 0));
		assertEquals(Boolean.TRUE, RestaurantHomeService.openNow("OPEN", mon, at(12, 0)));
		assertEquals(Boolean.FALSE, RestaurantHomeService.openNow("OPEN", mon, at(10, 59)), "오늘 시간이 있으면 영업 전");
		assertEquals(Boolean.FALSE, RestaurantHomeService.openNow("OPEN", mon, at(21, 0)), "끝 시각은 포함하지 않는다");
		assertNull(RestaurantHomeService.openNow("UNKNOWN", mon, at(12, 0)), "OPEN이 아니면 영업 정보 없음");
		assertNull(RestaurantHomeService.openNow("OPEN", List.of(), at(12, 0)), "운영시간이 없으면 영업 정보 없음 (다모토리)");
		assertNull(RestaurantHomeService.openNow("OPEN", List.of(RestaurantHoursDto.empty("MON")), at(12, 0)), "빈 줄도 정보 없음");
		assertNull(RestaurantHomeService.openNow("OPEN", List.of(row("TUE", "11:00", "21:00", 0)), at(12, 0)), "다른 요일만 있으면 모른다");

		RestaurantHoursDto closed = RestaurantHoursDto.empty("MON"); closed.setClosedFlag("Y");
		assertEquals(Boolean.FALSE, RestaurantHomeService.openNow("OPEN", List.of(closed), at(12, 0)), "휴무일은 영업 전");
		RestaurantHoursDto allDay = RestaurantHoursDto.empty("MON"); allDay.setAllDayFlag("Y");
		assertEquals(Boolean.TRUE, RestaurantHomeService.openNow("OPEN", List.of(allDay), at(3, 0)));
	}

	@Test void openNowCarriesOvernightHoursFromYesterday() {
		List<RestaurantHoursDto> sunNight = List.of(row("SUN", "18:00", "02:00", 1));
		assertEquals(Boolean.TRUE, RestaurantHomeService.openNow("OPEN", sunNight, at(1, 30)), "일요일 밤 영업이 월요일 새벽까지 이어진다");
		assertNull(RestaurantHomeService.openNow("OPEN", sunNight, at(2, 0)), "새벽이 끝나면 오늘 줄이 없어 모른다");
		List<RestaurantHoursDto> monNight = List.of(row("MON", "18:00", "02:00", 1));
		assertEquals(Boolean.TRUE, RestaurantHomeService.openNow("OPEN", monNight, at(23, 0)));
		assertEquals(Boolean.FALSE, RestaurantHomeService.openNow("OPEN", monNight, at(1, 0)), "오늘 줄의 새벽은 아직 시작 전");
	}

	/* ---------- 리뷰 요청 ---------- */

	static class ReviewFake implements RestaurantReviewMapper {
		RestaurantReviewDto locked;
		int pending;
		List<String> inserted = new ArrayList<>();
		public RestaurantReviewStatsDto stats(Long f, Long b) { return new RestaurantReviewStatsDto(); }
		String show, status;	// 마지막으로 받은 거르기 값
		public List<RestaurantReviewDto> reviews(Long f, Long b, String show, int limit) { this.show = show; return List.of(); }
		public List<RestaurantReviewRequestDto> requests(Long b, String status) { this.status = status; return List.of(); }
		public RestaurantReviewDto lockReview(Long facilityId, Long reviewId) { return facilityId == 5002L ? locked : null; }
		public int countPending(Long reviewId, Long b) { return pending; }
		public int insertRequest(Long reviewId, Long b, String type, String reason, Long memberId) { inserted.add(type + ":" + b + ":" + reason); return 1; }
	}

	@Test void reviewRequestRules() {
		ReviewFake fake = new ReviewFake();
		RestaurantReviewService service = new RestaurantReviewService(fake);
		RestaurantReviewDto review = new RestaurantReviewDto(); review.setReviewId(1L); review.setHiddenFlag("N");
		fake.locked = review;

		service.request(owner, 1L, "DELETE", "  광고 리뷰입니다  ");
		assertEquals(List.of("DELETE:7:광고 리뷰입니다"), fake.inserted);

		assertThrows(IllegalArgumentException.class, () -> service.request(owner, 1L, "HIDE", "광고 리뷰입니다"));
		assertThrows(IllegalArgumentException.class, () -> service.request(owner, 1L, "EDIT", "짧음"));
		fake.pending = 1;
		assertThrows(IllegalStateException.class, () -> service.request(owner, 1L, "EDIT", "사실과 다른 내용"), "검토 중이면 다시 못 보낸다");
		fake.pending = 0;
		review.setHiddenFlag("Y");
		assertThrows(IllegalStateException.class, () -> service.request(owner, 1L, "EDIT", "사실과 다른 내용"), "이미 숨긴 리뷰");
		RestaurantOwnerDto other = new RestaurantOwnerDto(); other.setFacilityId(9L); other.setBusinessManagerId(8L);
		assertThrows(IllegalStateException.class, () -> service.request(other, 1L, "EDIT", "사실과 다른 내용"), "다른 식당 리뷰");
		assertEquals(1, fake.inserted.size());
	}

	@Test void reviewFiltersOnlyPassKnownValues() {
		ReviewFake fake = new ReviewFake();
		RestaurantReviewService service = new RestaurantReviewService(fake);
		service.reviews(owner, "month", 100); assertEquals("MONTH", fake.show);
		service.reviews(owner, "MONTH' OR 1=1", 100); assertNull(fake.show, "모르는 값은 전체");
		service.requests(owner, "pending"); assertEquals("PENDING", fake.status);
		service.requests(owner, null); assertNull(fake.status);
	}

	/* ---------- 소식 ---------- */

	static class NewsFake implements RestaurantNewsMapper {
		int ready = 1;
		List<RestaurantNewsDto> inserted = new ArrayList<>();
		public List<RestaurantNewsDto> findNews(Long r) { return List.of(); }
		public RestaurantNewsDto findOne(Long r, Long id) { return null; }
		public int sequenceReady() { return ready; }
		public int insertNews(RestaurantNewsDto n) { inserted.add(n); return 1; }
		public int updateNews(RestaurantNewsDto n) { return n.getNewsId() == 1L ? 1 : 0; }
		public int disableNews(Long r, Long id, Long m) { return id == 1L ? 1 : 0; }
	}

	static RestaurantNewsForm news(String title, String content) {
		RestaurantNewsForm f = new RestaurantNewsForm(); f.setTitle(title); f.setContent(content); return f;
	}

	@Test void newsRules() {
		NewsFake fake = new NewsFake();
		RestaurantNewsService service = new RestaurantNewsService(fake);
		service.create(owner, news(" 신메뉴 ", " 치즈 돈까스 출시 "));
		assertEquals("신메뉴", fake.inserted.get(0).getTitle());
		assertEquals(7002L, fake.inserted.get(0).getRestaurantId());
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, news("", "내용")));
		assertThrows(IllegalArgumentException.class, () -> service.create(owner, news("제목", "가".repeat(1001))));
		assertThrows(IllegalStateException.class, () -> service.update(owner, 2L, news("제목", "내용")), "다른 식당 · 삭제된 소식");
		assertThrows(IllegalStateException.class, () -> service.delete(owner, 2L));
		fake.ready = 0;
		IllegalStateException notReady = assertThrows(IllegalStateException.class, () -> service.create(owner, news("제목", "내용")));
		assertTrue(notReady.getMessage().contains("seq_restaurant_news"));
		owner.setRestaurantId(null);
		assertTrue(service.news(owner).isEmpty());
		assertThrows(IllegalStateException.class, () -> service.update(owner, 1L, news("제목", "내용")));
	}

	@Test void initialSkipsLeadingSymbols() {
		RestaurantOwnerDto o = new RestaurantOwnerDto();
		o.setFacilityName("#다모토리"); assertEquals("다", o.getInitial());
		o.setFacilityName("  한끼 식당"); assertEquals("한", o.getInitial());
		o.setFacilityName("★★"); assertEquals("★", o.getInitial());
		o.setFacilityName(null); assertEquals("", o.getInitial());
	}

	@Test void requestTypesMatchTheAdminContract() {
		assertEquals(Map.of("DELETE", "삭제 요청", "EDIT", "수정 요청"), RestaurantReviewService.TYPES);
		assertNull(RestaurantReviewService.TYPES.get(null), "JSP가 null 키로 읽어도 예외가 나지 않는다");
	}
}
