package com.hankki.app.admin;

import com.hankki.app.facility.mapper.FacilityMapper;
import com.hankki.app.facility.model.FacilityDto;
import com.hankki.app.facility.model.MapFacilityPageDto;
import com.hankki.app.facility.service.FacilityService;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** 지도 화면이 지도 영역이나 검색어에 맞는 시설만 나눠 받는지 실제 SQL로 H2에서 확인한다. */
class MapFacilityQueryTest {
    static final BigDecimal SW_LAT = new BigDecimal("37.50"), SW_LNG = new BigDecimal("127.00");
    static final BigDecimal NE_LAT = new BigDecimal("37.60"), NE_LNG = new BigDecimal("127.10");

    AdminDatabaseIntegrationTest fixture;
    FacilityService service;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        fixture.jdbc.execute("CREATE ALIAS IF NOT EXISTS TO_NUMBER FOR \"java.lang.Long.parseLong(java.lang.String)\"");	// H2에 없는 Oracle 함수
        service = new FacilityService(fixture.context.getBean(FacilityMapper.class));
    }
    @AfterEach void close() { fixture.close(); }

    private void facility(long id, String type, String name, String address, String lat, String lng) {
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,address,latitude,longitude,operation_status) VALUES (?,?,?,?,?,?,'OPEN')",
            id, type, name, address, lat == null ? null : new BigDecimal(lat), lng == null ? null : new BigDecimal(lng));
    }
    private List<Long> ids(MapFacilityPageDto page) {
        return page.getFacilities().stream().map(FacilityDto::getFacilityId).collect(Collectors.toList());
    }
    private MapFacilityPageDto area() { return service.findMapFacilities(SW_LAT, SW_LNG, NE_LAT, NE_LNG, null); }

    @Test void returnsOnlyPlacesInsideTheArea() {
        facility(70001, "RESTAURANT", "영역 안 식당", "서울", "37.55", "127.05");
        facility(70002, "PARKING", "영역 안 주차장", "서울", "37.56", "127.06");
        facility(70003, "RESTAURANT", "영역 밖 식당", "서울", "37.70", "127.05");
        facility(70004, "RESTAURANT", "좌표 없는 식당", "서울", null, null);

        List<Long> found = ids(area());
        assertTrue(found.containsAll(List.of(70001L, 70002L)));
        assertFalse(found.contains(70003L));
        assertFalse(found.contains(70004L));
    }

    @Test void limitsEachTypeAndSaysThereIsMore() {
        for (long id = 71000; id < 71201; id++) facility(id, "RESTAURANT", "식당 " + id, "서울", "37.55", "127.05");
        facility(72000, "PARKING", "주차장", "서울", "37.55", "127.05");

        MapFacilityPageDto page = area();
        assertEquals(200, page.getFacilities().stream().filter(f -> "RESTAURANT".equals(f.getFacilityType())).count());
        assertTrue(page.isMoreFoods());
        assertFalse(page.isMoreParks());
        assertTrue(ids(page).contains(72000L));
    }

    @Test void placesWithReviewsComeFirstSoFiltersCanFindThem() {
        for (long id = 73000; id < 73201; id++) facility(id, "RESTAURANT", "식당 " + id, "서울", "37.55", "127.05");
        fixture.jdbc.update("INSERT INTO tblReview(review_id,facility_id,member_id,score,content) VALUES (79001,73200,1,5,'좋아요')");

        assertEquals(73200L, area().getFacilities().get(0).getFacilityId());
    }

    @Test void keywordSearchesEverywhereIncludingPlacesWithoutCoordinates() {
        facility(74001, "RESTAURANT", "Hanok Kitchen", "서울", null, null);
        facility(74002, "RESTAURANT", "다른 식당", "서울 hanok로 1", "37.90", "127.90");
        facility(74003, "RESTAURANT", "관계없는 식당", "부산", "37.55", "127.05");

        List<Long> found = ids(service.findMapFacilities(null, null, null, null, " hanok "));
        assertTrue(found.containsAll(List.of(74001L, 74002L)));
        assertFalse(found.contains(74003L));
    }

    @Test void everyWordMustMatchNameOrAddress() {
        facility(77001, "RESTAURANT", "바삭 치킨", "서울 강남구 역삼로 1", "37.55", "127.05");
        facility(77002, "RESTAURANT", "바삭 치킨", "서울 마포구 합정로 1", "37.55", "127.05");
        facility(77003, "RESTAURANT", "강남 국수", "서울 강남구 역삼로 2", "37.55", "127.05");

        assertEquals(List.of(77001L), ids(service.findMapFacilities(null, null, null, null, "강남구  치킨")));
    }

    @Test void keywordTreatsPercentAsPlainText() {
        facility(75001, "RESTAURANT", "할인 100% 식당", "서울", "37.55", "127.05");
        facility(75002, "RESTAURANT", "할인 1000 식당", "서울", "37.55", "127.05");

        assertEquals(List.of(75001L), ids(service.findMapFacilities(null, null, null, null, "100%")));
    }

    @Test void emptyHoursAreNotShownButRealHoursAre() {
        facility(78001, "PARKING", "시간 없는 주차장", "서울", "37.55", "127.05");
        facility(78002, "PARKING", "시간 있는 주차장", "서울", "37.55", "127.05");
        fixture.jdbc.update("INSERT INTO tblFacilityHours(hours_id,facility_id,day_type) VALUES (78101,78001,'MON')");
        fixture.jdbc.update("INSERT INTO tblFacilityHours(hours_id,facility_id,day_type,start_time,end_time) VALUES (78102,78002,'MON','09:00','18:00')");

        assertNull(service.findMapFacility(78001L).getOperationHours());
        assertEquals("월 09:00~18:00", service.findMapFacility(78002L).getOperationHours());
    }

    @Test void nearbyPlacesComeNearestFirstWithTheRealTotal() {
        BigDecimal lat = new BigDecimal("37.5500000"), lng = new BigDecimal("127.0500000");
        for (int i = 1; i <= 45; i++) facility(79000 + i, "PARKING", "주변 주차장 " + i, "서울", "37.55" + String.format("%03d", 45 - i), "127.05");	// 번호가 클수록 가깝다
        facility(79100, "PARKING", "반경 밖 주차장", "서울", "37.5600", "127.05");
        facility(79101, "RESTAURANT", "주변 식당", "서울", "37.5501", "127.05");

        var page = service.findNearFacilities(lat, lng, 500, "park");
        assertEquals(45, page.getTotal());
        assertEquals(45, page.getFacilities().size());
        assertEquals(79045L, page.getFacilities().get(0).getFacilityId());
        assertFalse(ids(new MapFacilityPageDto(page.getFacilities(), false, false)).contains(79100L));
        assertEquals(List.of(79101L), service.findNearFacilities(lat, lng, 500, "food").getFacilities().stream().map(FacilityDto::getFacilityId).collect(Collectors.toList()));
        assertThrows(IllegalArgumentException.class, () -> service.findNearFacilities(lat, lng, 5000, "park"));
    }

    @Test void parkingStatusExpiresAfterTwentyMinutesEvenWithoutValidUntil() {
        parkingStatus(80001, 25, null);
        FacilityDto result = service.findMapFacility(80001L);
        assertTrue(result.isParkingStatusExpired());
        assertNull(result.getParkingFreeSpaces());
        assertNull(result.getParkingSpaceAvailable());
        assertNull(result.getParkingCrowdLevel());
        assertTrue(result.getParkingUpdatedMinutes() >= 25);
        assertEquals(30, result.getParkingBaseSpaces());
        assertTrue(area().getFacilities().stream().filter(f -> f.getFacilityId() == 80001L).findFirst().get().isParkingStatusExpired());
        assertTrue(service.findNearFacilities(new BigDecimal("37.55"), new BigDecimal("127.05"), 500, "park")
                .getFacilities().get(0).isParkingStatusExpired());
    }

    @Test void parkingStatusKeepsFreshValuesAndHonorsAnEarlierExpiry() {
        parkingStatus(80002, 5, null);
        assertFalse(service.findMapFacility(80002L).isParkingStatusExpired());
        assertEquals(7, service.findMapFacility(80002L).getParkingFreeSpaces());
        fixture.jdbc.update("UPDATE tblParkingStatus SET valid_until=? WHERE parking_id=80002",
                java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(30)));
        assertTrue(service.findMapFacility(80002L).isParkingStatusExpired());
        assertNull(service.findMapFacility(80002L).getParkingFreeSpaces());
    }

    @Test void aFutureExpiryDoesNotExtendOldStatusAndMissingTimeIsNotCurrent() {
        parkingStatus(80003, 25, java.sql.Timestamp.from(java.time.Instant.now().plusSeconds(3600)));
        assertTrue(service.findMapFacility(80003L).isParkingStatusExpired());
        fixture.jdbc.update("UPDATE tblParkingStatus SET checked_at=NULL WHERE parking_id=80003");
        FacilityDto unknown = service.findMapFacility(80003L);
        assertNull(unknown.getParkingUpdatedMinutes());
        assertNull(unknown.getParkingFreeSpaces());
        assertNull(unknown.getParkingCrowdLevel());
    }

    private MapFacilityPageDto filtered(String... filters) { return service.findMapFacilities(SW_LAT, SW_LNG, NE_LAT, NE_LNG, null, List.of(filters)); }
    private void review(long reviewId, long facilityId, int score) {
        fixture.jdbc.update("INSERT INTO tblReview(review_id,facility_id,member_id,score,content) VALUES (?,?,1,?,'좋아요')", reviewId, facilityId, score);
    }
    private void offers(long facilityId, long serviceId, String serviceName) {
        fixture.jdbc.update("INSERT INTO tblRestaurantDetail(restaurant_id,facility_id) VALUES (?,?)", facilityId, facilityId);
        fixture.jdbc.update("INSERT INTO tblRestaurantService(service_id,service_name) VALUES (?,?)", serviceId, serviceName);
        fixture.jdbc.update("INSERT INTO tblRestaurantServiceSelection(service_selection_id,service_id,restaurant_id) VALUES (?,?,?)", facilityId, serviceId, facilityId);
    }

    @Test void filterFindsPlacesBeyondTheFirstTwoHundred() {
        for (long id = 78000; id < 78250; id++) {
            facility(id, "RESTAURANT", "식당 " + id, "서울", "37.55", "127.05");
            review(id, id, 3);
        }
        offers(78249, 91, "단체석");

        assertEquals(List.of(78249L), ids(filtered("group")));
        assertFalse(filtered("group").isMoreFoods());
    }

    @Test void ratingFilterUsesTheSameRoundedAverageAsTheScreen() {
        facility(78301, "RESTAURANT", "평균 4.5", "서울", "37.55", "127.05");
        facility(78302, "RESTAURANT", "평균 4.0", "서울", "37.55", "127.05");
        review(78301, 78301, 5);
        review(78302, 78301, 4);
        review(78303, 78302, 4);

        assertEquals(List.of(78301L), ids(filtered("rate")));
    }

    @Test void openAndParkingFiltersOnlyNarrowTheirOwnKind() {
        facility(78401, "RESTAURANT", "영업 중 식당", "서울", "37.55", "127.05");
        facility(78402, "RESTAURANT", "쉬는 식당", "서울", "37.55", "127.05");
        fixture.jdbc.update("UPDATE tblFacility SET operation_status='CLOSED_TODAY' WHERE facility_id=78402");
        facility(78403, "PARKING", "무료 주차장", "서울", "37.55", "127.05");
        facility(78404, "PARKING", "유료 주차장", "서울", "37.55", "127.05");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id,free_flag,large_car_flag) VALUES (78403,78403,'Y','N')");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id,free_flag,large_car_flag) VALUES (78404,78404,'N','Y')");

        List<Long> open = ids(filtered("open"));
        assertTrue(open.contains(78401L));
        assertFalse(open.contains(78402L));
        assertTrue(open.containsAll(List.of(78403L, 78404L)));
        List<Long> free = ids(filtered("free"));
        assertTrue(free.containsAll(List.of(78401L, 78402L, 78403L)));
        assertFalse(free.contains(78404L));
        assertFalse(ids(filtered("large")).contains(78403L));
    }

    @Test void unknownFilterIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> filtered("drop table"));
    }

    private void parkingStatus(long id, int minutesAgo, java.sql.Timestamp validUntil) {
        facility(id, "PARKING", "현황 시험 주차장", "서울", "37.55", "127.05");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id,total_spaces) VALUES (?,?,30)", id, id);
        fixture.jdbc.update("INSERT INTO tblParkingStatus(parking_status_id,parking_id,input_mode,free_spaces,space_available,base_spaces,crowd_level,checked_at,valid_until) VALUES (?,?,'COUNT',7,'Y',30,'LOW',?,?)",
                id, id, java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(minutesAgo * 60L).truncatedTo(java.time.temporal.ChronoUnit.SECONDS)), validUntil);
    }

    @Test void rejectsRequestsThatWouldReadEverything() {
        assertThrows(IllegalArgumentException.class, () -> service.findMapFacilities(null, null, null, null, "  "));
        assertThrows(IllegalArgumentException.class, () -> service.findMapFacilities(SW_LAT, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.findMapFacilities(NE_LAT, SW_LNG, SW_LAT, NE_LNG, null));
    }

    @Test void findsOnePlaceWithoutCoordinatesAndSkipsUnusable() {
        facility(76001, "RESTAURANT", "좌표 없는 식당", "서울", null, null);
        facility(76002, "RESTAURANT", "숨긴 식당", "서울", "37.55", "127.05");
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=76002");

        assertEquals("좌표 없는 식당", service.findMapFacility(76001L).getFacilityName());
        assertNull(service.findMapFacility(76002L));
    }
}
