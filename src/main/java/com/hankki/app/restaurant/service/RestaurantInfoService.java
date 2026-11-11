package com.hankki.app.restaurant.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.common.OracleVarchar;
import com.hankki.app.restaurant.mapper.RestaurantInfoMapper;
import com.hankki.app.restaurant.model.RestaurantHolidayDto;
import com.hankki.app.restaurant.model.RestaurantHoursDto;
import com.hankki.app.restaurant.model.RestaurantInfoDto;
import com.hankki.app.restaurant.model.RestaurantInfoForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.model.RestaurantServiceDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantInfoService {	// 내 식당 > 식당 정보 관리 (F-33-02)

	public static final Set<String> STATUSES = Set.of("OPEN", "UNKNOWN", "CLOSED");	// 관리자 시설 관리와 같은 값
	private static final String TIME = "([01]\\d|2[0-3]):[0-5]\\d";

	private final RestaurantInfoMapper mapper;

	public RestaurantInfoDto info(RestaurantOwnerDto owner) {
		return mapper.findInfo(owner.getFacilityId(), owner.getRestaurantId());
	}

	/** 월 ~ 일, 공휴일 순서로 8줄. DB에 없는 요일은 '정보 없음' 줄로 채운다 */
	public List<RestaurantHoursDto> hours(RestaurantOwnerDto owner) {
		Map<String, RestaurantHoursDto> saved = new HashMap<>();
		for (RestaurantHoursDto row : mapper.findHours(owner.getFacilityId())) saved.put(row.getDayType(), row);
		List<RestaurantHoursDto> rows = new ArrayList<>();
		for (String day : RestaurantHoursDto.DAYS.keySet()) rows.add(saved.getOrDefault(day, RestaurantHoursDto.empty(day)));
		return rows;
	}

	public List<RestaurantServiceDto> services(RestaurantOwnerDto owner) {
		return mapper.findServices(owner.getRestaurantId());
	}

	@Transactional
	public void save(RestaurantOwnerDto owner, RestaurantInfoForm form) {
		String name = text(form.getFacilityName(), 200, "식당 이름", true);
		String phone = text(form.getPhone(), 30, "연락처", false);
		if (phone != null && !phone.matches("[0-9+()\\- ]+")) throw new IllegalArgumentException("연락처는 숫자와 - 만 입력해 주세요.");
		String status = form.getOperationStatus();
		if (!STATUSES.contains(status)) throw new IllegalArgumentException("영업 상태를 골라 주세요.");
		String foodType = text(form.getFoodType(), 50, "업종", false);
		String intro = text(form.getIntroText(), 1000, "식당 소개", false);
		String parking = text(form.getParkingText(), 500, "주차 안내", false);
		List<RestaurantHoursDto> hours = hoursOf(form.getHours());
		Map<String, String> holidays = form.isSpecialsShown() ? holidaysOf(form.getSpecials(), LocalDate.now()) : Map.of();

		if (mapper.lockFacility(owner.getFacilityId()) == null) throw new IllegalStateException("식당 정보를 찾을 수 없어요. 화면을 새로 열어 주세요.");
		if (mapper.updateFacility(owner.getFacilityId(), name, phone, status, owner.getMemberId()) != 1)
			throw new IllegalStateException("식당 정보를 저장하지 못했어요. 화면을 새로 열어 주세요.");
		if (owner.getRestaurantId() != null) mapper.updateDetail(owner.getRestaurantId(), foodType, intro, parking, owner.getMemberId());

		Map<String, RestaurantHoursDto> before = new HashMap<>();
		for (RestaurantHoursDto row : mapper.findHours(owner.getFacilityId())) before.put(row.getDayType(), row);
		for (RestaurantHoursDto row : hours) {
			if (before.containsKey(row.getDayType())) {
				mapper.updateHours(owner.getFacilityId(), row, owner.getMemberId());
			} else if (!"NONE".equals(row.getMode())) {	// 없던 요일은 값이 있을 때만 새 줄을 만든다
				mapper.insertHours(owner.getFacilityId(), row, owner.getMemberId());
			}
		}

		if (form.isServicesShown() && owner.getRestaurantId() != null) saveServices(owner, form.getServices());
		if (form.isSpecialsShown()) saveHolidays(owner, holidays);
	}

	/** 특별 휴무일을 화면용 묶음으로: 이어진 날짜에 사유가 같으면 한 줄 [{from, to, why}] */
	public List<Map<String, String>> holidays(RestaurantOwnerDto owner) {
		List<Map<String, String>> ranges = new ArrayList<>();
		Map<String, String> last = null;
		for (RestaurantHolidayDto row : mapper.findHolidays(owner.getFacilityId())) {
			String why = row.getNoticeText() == null ? "" : row.getNoticeText();
			if (last != null && last.get("why").equals(why)
					&& LocalDate.parse(last.get("to")).plusDays(1).toString().equals(row.getApplyDay())) {
				last.put("to", row.getApplyDay());
				continue;
			}
			if (last != null && last.get("to").equals(row.getApplyDay())) continue;	// 같은 날짜 행이 둘이면 하나만
			last = new LinkedHashMap<>();
			last.put("from", row.getApplyDay());
			last.put("to", row.getApplyDay());
			last.put("why", why);
			ranges.add(last);
		}
		return ranges;
	}

	/** 특별 휴무일: 화면에 남은 날짜만 휴무로 둔다. 빠진 날짜는 사용 안 함, 새 날짜는 추가, 사유가 바뀐 날짜만 고친다 */
	private void saveHolidays(RestaurantOwnerDto owner, Map<String, String> want) {
		Set<String> kept = new HashSet<>();
		for (RestaurantHolidayDto row : mapper.findHolidays(owner.getFacilityId())) {
			String day = row.getApplyDay();
			if (!want.containsKey(day) || !kept.add(day)) {	// 뺀 날짜, 또는 같은 날짜의 두 번째 행
				mapper.removeHoliday(owner.getFacilityId(), row.getHoursExceptionId(), owner.getMemberId());
			} else if (!Objects.equals(want.get(day), row.getNoticeText())) {
				mapper.updateHolidayNote(owner.getFacilityId(), row.getHoursExceptionId(), want.get(day), owner.getMemberId());
			}
		}
		for (Map.Entry<String, String> day : want.entrySet())
			if (!kept.contains(day.getKey())) mapper.insertHoliday(owner.getFacilityId(), day.getKey(), day.getValue(), owner.getMemberId());
	}

	/** 화면의 특별 휴무일 묶음을 날짜 → 사유로 펼친다. 지난 날짜 · 1년 뒤 · 31일 넘는 묶음 · 겹치는 날짜는 받지 않는다 */
	public static Map<String, String> holidaysOf(List<RestaurantInfoForm.Special> input, LocalDate today) {
		Map<String, String> days = new TreeMap<>();
		for (RestaurantInfoForm.Special in : input == null ? List.<RestaurantInfoForm.Special>of() : input) {
			if (in == null) continue;
			LocalDate from, to;
			try {
				from = LocalDate.parse(in.getFrom().trim());
				to = in.getTo() == null || in.getTo().isBlank() ? from : LocalDate.parse(in.getTo().trim());
			} catch (RuntimeException e) {
				throw new IllegalArgumentException("특별 휴무일 날짜가 올바르지 않아요.");
			}
			if (from.isBefore(today)) throw new IllegalArgumentException("지난 날짜는 특별 휴무일로 등록할 수 없어요.");
			if (to.isBefore(from)) throw new IllegalArgumentException("특별 휴무일의 종료일이 시작일보다 빨라요.");
			if (to.isAfter(today.plusYears(1))) throw new IllegalArgumentException("특별 휴무일은 1년 안의 날짜만 등록할 수 있어요.");
			if (from.plusDays(30).isBefore(to)) throw new IllegalArgumentException("특별 휴무일은 한 번에 31일까지 등록할 수 있어요.");
			String why = in.getWhy() == null ? "" : in.getWhy().strip();
			if (why.length() > 20) throw new IllegalArgumentException("휴무 사유는 20자까지 쓸 수 있어요.");
			for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
				if (days.containsKey(d.toString())) throw new IllegalArgumentException("특별 휴무일 날짜가 겹쳐요.");
				days.put(d.toString(), why.isEmpty() ? null : why);
			}
		}
		return days;
	}

	/** 시설 조건: 체크한 것은 켜고, 뺀 것은 끈다. 바뀐 조건만 저장한다 */
	private void saveServices(RestaurantOwnerDto owner, List<Long> picked) {
		Set<Long> want = new HashSet<>();
		for (Long id : picked == null ? List.<Long>of() : picked) if (id != null) want.add(id);
		Set<Long> usable = new HashSet<>(mapper.lockServices());
		if (!usable.containsAll(want)) throw new IllegalArgumentException("없는 시설 조건이 들어 있어요. 화면을 새로 열어 주세요.");

		Map<Long, Boolean> now = new HashMap<>();	// 조건 번호 → 지금 켜져 있는지 (행이 없으면 빠짐)
		for (RestaurantServiceDto row : mapper.findSelections(owner.getRestaurantId())) now.put(row.getServiceId(), row.isSelected());
		for (Long id : usable) {
			boolean on = want.contains(id);
			Boolean was = now.get(id);
			if (was == null) {
				if (on) mapper.insertSelection(owner.getRestaurantId(), id, owner.getMemberId());
			} else if (was != on) {
				mapper.updateSelection(owner.getRestaurantId(), id, on ? "Y" : "N", owner.getMemberId());
			}
		}
	}

	/** 화면의 요일별 입력을 DB 값으로. 모르는 요일 · 중복 요일 · 잘못된 시간은 저장하지 않는다 */
	static List<RestaurantHoursDto> hoursOf(List<RestaurantInfoForm.Hours> input) {
		List<RestaurantHoursDto> rows = new ArrayList<>();
		Set<String> seen = new HashSet<>();
		for (RestaurantInfoForm.Hours in : input == null ? List.<RestaurantInfoForm.Hours>of() : input) {
			if (in == null || in.getDayType() == null) continue;
			String day = in.getDayType();
			String label = RestaurantHoursDto.DAYS.get(day);
			if (label == null || !seen.add(day)) throw new IllegalArgumentException("운영시간의 요일 값이 올바르지 않아요.");
			RestaurantHoursDto row = RestaurantHoursDto.empty(day);
			String mode = in.getMode() == null ? "NONE" : in.getMode();
			switch (mode) {
				case "CLOSED": row.setClosedFlag("Y"); break;
				case "ALLDAY": row.setAllDayFlag("Y"); row.setClosedFlag("N"); break;
				case "NONE": break;
				case "OPEN":
					String open = in.getOpen() == null ? "" : in.getOpen().trim();
					String close = in.getClose() == null ? "" : in.getClose().trim();
					if (!open.matches(TIME) || !close.matches(TIME)) throw new IllegalArgumentException(label + " 영업 시작 · 종료 시간을 모두 입력해 주세요.");
					if (open.equals(close)) throw new IllegalArgumentException(label + " 시작과 종료 시간이 같아요. 하루 종일이면 '24시간'을 골라 주세요.");
					row.setStartTime(open);
					row.setEndTime(close);
					row.setClosedFlag("N");
					row.setEndDayOffset(close.compareTo(open) < 0 ? 1 : 0);	// 22:00 ~ 02:00 처럼 자정을 넘기면 다음 날
					break;
				default: throw new IllegalArgumentException(label + " 영업 방식을 골라 주세요.");
			}
			rows.add(row);
		}
		return rows;
	}

	private static String text(String value, int bytes, String name, boolean required) {	// 앞뒤 공백을 지우고 DB 칸(바이트)에 맞는지 확인
		String clean = value == null ? "" : value.strip();
		if (clean.isEmpty()) {
			if (required) throw new IllegalArgumentException(name + "을(를) 입력해 주세요.");
			return null;
		}
		if (!OracleVarchar.fitsUtf8Bytes(clean, bytes))
			throw new IllegalArgumentException(name + "은(는) " + bytes + "바이트까지 쓸 수 있어요. 한글은 글자당 3바이트예요.");
		return clean;
	}

}
