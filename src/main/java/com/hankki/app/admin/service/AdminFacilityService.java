package com.hankki.app.admin.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.admin.mapper.AdminFacilityMapper;
import com.hankki.app.admin.model.AdminFacilityDto;
import com.hankki.app.admin.model.AdminFacilityHoursDto;
import com.hankki.app.admin.model.AdminFacilityOperationRequest;
import com.hankki.app.admin.model.AdminFacilitySearchRequest;
import com.hankki.app.admin.model.AdminFacilityServiceDto;
import com.hankki.app.admin.model.AdminFacilityStatsDto;
import com.hankki.app.admin.model.AdminFacilityUpdateRequest;
import com.hankki.app.admin.model.AdminFacilityUsableRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminFacilityService {

	private static final int MAX_BATCH = 100;
	private static final Set<String> OPERATION_STATUSES = Set.of("OPEN", "UNKNOWN", "CLOSED");

	private final AdminFacilityMapper facilityMapper;

	public List<AdminFacilityDto> findList(AdminFacilitySearchRequest search) {

		search.normalizePage();

		//탭 값이 없거나 이상하면 맛집 탭
		if (!"PARKING".equals(search.getFacilityType())) {
			search.setFacilityType("RESTAURANT");
		}

		return facilityMapper.findList(search);
	}

	public long countList(AdminFacilitySearchRequest search) {

		return facilityMapper.countList(search);
	}

	public AdminFacilityStatsDto findStats() {

		return facilityMapper.findStats();
	}

	public List<String> findDistricts(String facilityType) {

		return facilityMapper.findDistricts(facilityType);
	}

	public AdminFacilityDto findById(Long facilityId) {

		return facilityMapper.findById(facilityId);
	}

	public List<AdminFacilityHoursDto> findHours(Long facilityId) {

		return facilityMapper.findHours(facilityId);
	}

	public List<AdminFacilityServiceDto> findServices(Long facilityId) {

		return facilityMapper.findServices(facilityId);
	}

	public boolean updateUsable(AdminFacilityUsableRequest request) {

		if (!"Y".equals(request.getUsableFlag()) && !"N".equals(request.getUsableFlag())) {
			throw new IllegalArgumentException("서비스 노출 값이 올바르지 않습니다.");
		}

		return facilityMapper.updateUsable(request) == 1;
	}

	//시설 기본정보 수정 (F-30-01). 좌표가 잘못되면 저장하지 않는다
	public boolean updateInfo(AdminFacilityUpdateRequest request) {

		String name = trim(request.getFacilityName());
		if (name == null) {
			throw new IllegalArgumentException("시설 이름을 입력해 주세요.");
		}
		String address = trim(request.getAddress());
		String detail = trim(request.getAddressDetail());
		String phone = trim(request.getPhone());
		checkLength(name, 200, "시설 이름");
		checkLength(address, 300, "주소");
		checkLength(detail, 200, "상세 주소");
		checkLength(phone, 30, "전화번호");

		String latitude = trim(request.getLatitude());
		String longitude = trim(request.getLongitude());
		if ((latitude == null) != (longitude == null)) {
			throw new IllegalArgumentException("위도와 경도는 함께 입력해 주세요.");
		}
		BigDecimal latitudeValue = coordinate(latitude, 33, 39, "위도");
		BigDecimal longitudeValue = coordinate(longitude, 124, 132, "경도");

		request.setFacilityName(name);
		request.setAddress(address);
		request.setAddressDetail(detail);
		request.setPhone(phone);

		return facilityMapper.updateInfo(request, latitudeValue, longitudeValue) == 1;
	}

	//운영 상태 변경. 폐업은 일반 지도와 검색에서 빠진다 (F-32-02)
	public boolean updateOperation(AdminFacilityOperationRequest request) {

		if (!OPERATION_STATUSES.contains(request.getOperationStatus() == null ? "" : request.getOperationStatus())) {
			throw new IllegalArgumentException("운영 상태 값이 올바르지 않습니다.");
		}

		return facilityMapper.updateOperation(request) == 1;
	}

	//선택한 시설의 노출을 한 번에 바꾼다. 실패하면 전부 되돌리고, 바뀐 건수를 돌려준다
	@Transactional(rollbackFor = Exception.class)
	public int updateUsableBatch(List<Long> facilityIds, String usableFlag, Long adminMemberId) {

		if (facilityIds == null || facilityIds.isEmpty()) {
			throw new IllegalArgumentException("시설을 선택해 주세요.");
		}
		if (facilityIds.size() > MAX_BATCH) {
			throw new IllegalArgumentException("한 번에 " + MAX_BATCH + "건까지 처리할 수 있습니다.");
		}

		int changed = 0;
		for (Long facilityId : facilityIds) {
			AdminFacilityUsableRequest request = new AdminFacilityUsableRequest();
			request.setFacilityId(facilityId);
			request.setUsableFlag(usableFlag);
			request.setAdminMemberId(adminMemberId);
			if (updateUsable(request)) {
				changed++;
			}
		}
		return changed;
	}

	private String trim(String value) {

		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		return value.trim();
	}

	//DB 칼럼이 BYTE 단위라서 바이트로 센다
	private void checkLength(String value, int bytes, String label) {

		if (value != null && value.getBytes(StandardCharsets.UTF_8).length > bytes) {
			throw new IllegalArgumentException(label + "이(가) 너무 깁니다.");
		}
	}

	//대한민국 범위를 벗어난 좌표는 받지 않는다
	private BigDecimal coordinate(String value, int min, int max, String label) {

		if (value == null) {
			return null;
		}
		BigDecimal number;
		try {
			number = new BigDecimal(value);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(label + "는 숫자로 입력해 주세요.");
		}
		if (number.compareTo(BigDecimal.valueOf(min)) < 0 || number.compareTo(BigDecimal.valueOf(max)) > 0) {
			throw new IllegalArgumentException(label + "가 서비스 지역을 벗어납니다. (" + min + "~" + max + ")");
		}
		return number;
	}

}
