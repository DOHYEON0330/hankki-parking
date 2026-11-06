package com.hankki.app.admin;

import com.hankki.app.facility.service.FacilityService;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.model.MemberApplyPlaceDto;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** 업체 신청의 시설 찾기가 전체 시설이 아니라 검색어에 맞는 몇 건만 읽는지 실제 SQL로 H2에서 확인한다. */
class MemberApplyPlaceQueryTest {
    AdminDatabaseIntegrationTest fixture;
    MyPageMapper mapper;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        mapper = fixture.context.getBean(MyPageMapper.class);
    }
    @AfterEach void close() { fixture.close(); }

    private void facility(long id, String type, String name, String address) {
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,address,operation_status) VALUES (?,?,?,?,'OPEN')", id, type, name, address);
    }
    private List<MemberApplyPlaceDto> find(String type, String keyword, int size) {
        return mapper.findApplyPlaces(type, FacilityService.keywordPatterns(keyword), size);
    }
    private List<Long> ids(List<MemberApplyPlaceDto> list) {
        return list.stream().map(MemberApplyPlaceDto::getFacilityId).collect(Collectors.toList());
    }

    @Test void readsOnlyTheRequestedCount() {
        for (long id = 80000; id < 80040; id++) facility(id, "RESTAURANT", "찾기시험 식당 " + id, "서울");
        assertEquals(30, find("RESTAURANT", "찾기시험", 30).size());
    }

    @Test void filtersByTypeAndEveryWord() {
        facility(81001, "RESTAURANT", "찾기시험 치킨", "서울 강남구");
        facility(81002, "RESTAURANT", "찾기시험 치킨", "서울 마포구");
        facility(81003, "PARKING", "찾기시험 치킨 주차장", "서울 강남구");

        assertEquals(List.of(81001L), ids(find("RESTAURANT", "찾기시험 강남구", 30)));
        assertEquals(List.of(81003L), ids(find("PARKING", "찾기시험", 30)));
    }

    @Test void marksLinkedPlacesAndSkipsUnusable() {
        facility(82001, "RESTAURANT", "연결시험 식당", "서울");
        facility(82002, "RESTAURANT", "연결시험 숨긴 식당", "서울");
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=82002");
        assertEquals(List.of(82001L), ids(find("RESTAURANT", "연결시험", 30)));
        assertFalse(find("RESTAURANT", "연결시험", 30).get(0).isLinked());
    }
}
