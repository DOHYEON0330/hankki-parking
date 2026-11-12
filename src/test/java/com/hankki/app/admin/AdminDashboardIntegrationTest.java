package com.hankki.app.admin;

import com.hankki.app.admin.mapper.AdminDashboardMapper;
import com.hankki.app.admin.model.*;
import com.hankki.app.admin.service.AdminDashboardService;
import com.hankki.app.review.service.ReviewService;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.junit.jupiter.api.Assertions.*;

/** Actual production SELECTs/services in isolated H2; no shared Oracle data is created. */
class AdminDashboardIntegrationTest {
    AdminDatabaseIntegrationTest fixture;
    AdminDashboardMapper mapper;
    AdminDashboardService service;
    final Timestamp asOf=Timestamp.valueOf("2026-11-03 12:00:00");
    @BeforeEach void setup() {
        fixture=new AdminDatabaseIntegrationTest();fixture.setup();
        mapper=fixture.context.getBean(AdminDashboardMapper.class);service=fixture.context.getBean(AdminDashboardService.class);
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST_ROOM')");
        fixture.jdbc.update("INSERT INTO tblReportCategory(report_item_id,item_code,item_name) VALUES (1,'TEST_ITEM','테스트 항목')");
    }
    @AfterEach void close() {fixture.close();}
    @Test void emptyMetricsAreRealZerosAndShapesHaveAllPeriodsHoursAndSources() {
        AdminDashboardView view=service.dashboard(1,"MONTH");
        assertEquals(6,view.getBusinessRows().size());assertEquals(7,view.getSignups().size());
        assertEquals(7,view.getReportHeatmap().size());assertTrue(view.getReportHeatmap().stream().allMatch(r->r.size()==24));
        assertEquals(0,view.getReportTotal());assertEquals(2,view.getApiSources().size());
        assertTrue(view.getApiSources().stream().allMatch(r->r.getFacilities()==0&&r.getLastCreatedAt()==null));
        assertEquals(0,view.getMetrics().getTodayMessages());assertEquals(0,view.getMetrics().getTodayReports());
        assertEquals(0,BigDecimal.ZERO.compareTo(view.getMetrics().getPositivePoints()));
        assertTrue(view.getBusinessRows().stream().allMatch(r->r.getApprovalHeight()==0&&r.getRevocationHeight()==0));
    }
    @Test void messageCountsUseOriginalSentTimeAndCurrentVisibilityRoomAndFacility() {
        message(1,"2026-11-03 00:00:00");message(2,"2026-11-03 12:00:00");
        message(3,"2026-11-02 23:59:59");message(4,"2026-11-03 12:00:01");
        message(5,"2026-11-03 03:00:00");message(6,"2026-11-03 04:00:00");
        fixture.jdbc.update("UPDATE tblChatMessage SET hidden_flag='Y' WHERE message_id=5");
        fixture.jdbc.update("UPDATE tblChatMessage SET usable_flag='N' WHERE message_id=6");
        fixture.jdbc.update("UPDATE tblChatMessage SET created_at=DATE '2000-01-01'");
        assertEquals(2,mapper.metrics(asOf).getTodayMessages());
        fixture.jdbc.update("UPDATE tblChatRoom SET usable_flag='N' WHERE room_id=1");assertEquals(0,mapper.metrics(asOf).getTodayMessages());
        fixture.jdbc.update("UPDATE tblChatRoom SET usable_flag='Y' WHERE room_id=1");
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=1");assertEquals(0,mapper.metrics(asOf).getTodayMessages());
    }
    @Test void receivedReportsAreNotReclassifiedAsApprovedOrGpsPassed() {
        report(1,"2026-11-03 00:00:00");report(2,"2026-11-03 12:00:00");
        report(3,"2026-11-02 23:59:59");report(4,"2026-11-03 12:00:01");report(5,"2026-11-03 01:00:00");
        fixture.jdbc.update("UPDATE tblMemberReport SET check_status='UNCONFIRMED',gps_status='UNKNOWN',created_at=DATE '2000-01-01'");
        fixture.jdbc.update("UPDATE tblMemberReport SET usable_flag='N' WHERE report_id=5");
        assertEquals(2,mapper.metrics(asOf).getTodayReports());
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=1");assertEquals(0,mapper.metrics(asOf).getTodayReports());
    }
    @Test void reportHourQueryUsesInclusive28CalendarDaysOriginalHourAndAsOfCeiling() {
        report(1,"2026-10-07 00:00:00");report(2,"2026-11-03 12:00:00");
        report(3,"2026-10-06 23:59:59");report(4,"2026-11-03 12:00:01");
        report(5,"2026-10-12 09:00:00");report(6,"2026-10-12 09:59:59");
        List<AdminReportHour> rows=mapper.reportHours(asOf);
        assertEquals(4,rows.stream().mapToLong(AdminReportHour::getTotal).sum());
        AdminReportHour monday=rows.stream().filter(r->r.getEventDay().toLocalDate().equals(LocalDate.of(2026,10,12))).findFirst().orElseThrow();
        assertEquals(9,monday.getHourOfDay());assertEquals(2,monday.getTotal());
    }
    @Test void heatmapFoldsDatesIntoIsoWeekdayAndHourWithBoundedLevels() {
        LocalDate today=today();LocalDate date=today.minusDays(1);
        report(1,date+" 09:00:00");report(2,date+" 09:10:00");report(3,date.minusDays(7)+" 09:20:00");
        AdminDashboardView view=service.dashboard(1,"MONTH");
        AdminReportHour cell=view.getReportHeatmap().get(date.getDayOfWeek().getValue()-1).get(9);
        assertEquals(3,cell.getTotal());assertEquals(5,cell.getLevel());assertEquals(3,view.getReportTotal());
        assertTrue(view.getReportHeatmap().stream().flatMap(List::stream).allMatch(c->c.getLevel()>=0&&c.getLevel()<=5));
    }
    @Test void pointSumsKeepBigDecimalPrecisionSignsAndAllLedgerStatuses() {
        point(1,"9999999999999999999",null,"2026-11-03 00:00:00");
        point(2,"1",null,"2026-11-03 01:00:00");point(3,"-1000",1L,"2026-11-03 12:00:00");
        point(4,"-20",null,"2026-11-03 04:00:00");point(5,"500",null,"2026-11-02 23:59:59");
        point(6,"600",null,"2026-11-03 12:00:01");
        fixture.jdbc.update("UPDATE tblPointTransaction SET usable_flag='N',created_at=DATE '2000-01-01' WHERE transaction_id=2");
        AdminDashboardMetrics m=mapper.metrics(asOf);
        assertEquals(0,new BigDecimal("10000000000000000000").compareTo(m.getPositivePoints()));
        assertEquals(0,new BigDecimal("-1020").compareTo(m.getNegativePoints()));assertEquals(1,m.getLinkedNegativeTransactions());
        assertEquals(0,fixture.jdbc.queryForObject("SELECT point_balance FROM tblMember WHERE member_id=2",BigDecimal.class).compareTo(BigDecimal.ZERO));
    }
    @Test void apiSourcesCountOnlyActiveLinkedRecordsByCreationNotUpdateTime() {
        sourceFacility(2,"RESTAURANT_API","2026-11-03 00:00:00");sourceFacility(3,"PARKING_API","2026-11-02 03:00:00");
        sourceFacility(4,"RESTAURANT_API","2026-11-03 12:00:01");sourceFacility(5,"PARKING_API","2026-11-03 05:00:00");
        fixture.jdbc.update("UPDATE tblFacility SET usable_flag='N' WHERE facility_id=5");
        fixture.jdbc.update("UPDATE tblFacility SET updated_at=TIMESTAMP '2026-11-03 11:00:00' WHERE facility_id=3");
        Map<String,AdminApiSourceSummary> rows=new HashMap<>();mapper.apiSources(asOf).forEach(r->rows.put(r.getSourceType(),r));
        assertEquals(1,rows.get("RESTAURANT_API").getFacilities());assertEquals(1,rows.get("RESTAURANT_API").getTodayFacilities());
        assertEquals(1,rows.get("PARKING_API").getFacilities());assertEquals(0,rows.get("PARKING_API").getTodayFacilities());
        assertEquals(Timestamp.valueOf("2026-11-02 03:00:00"),rows.get("PARKING_API").getLastCreatedAt());
    }
    @Test void businessQueryCountsEachTimestampWithoutGuessingStatusOrUniqueAccounts() {
        application(1,"2026-10-01 00:00:00","2026-11-03 11:00:00");
        application(2,"2026-10-01 12:00:00",null);application(3,"2026-11-03 12:00:01",null);
        application(4,"2026-09-30 23:59:59",null);application(5,"2026-10-01 03:00:00",null);
        fixture.jdbc.update("UPDATE tblBusinessApplication SET usable_flag='N' WHERE application_id=5");
        List<AdminBusinessPeriod> rows=mapper.businessDays(java.sql.Date.valueOf("2026-10-01"),asOf);
        assertEquals(2,rows.stream().mapToLong(AdminBusinessPeriod::getApprovals).sum());assertEquals(1,rows.stream().mapToLong(AdminBusinessPeriod::getRevocations).sum());
    }
    @Test void monthlyBusinessWindowIsSixCalendarMonthsAndFillsEmptyPeriods() {
        LocalDate month=today().withDayOfMonth(1);
        application(1,month.minusMonths(5)+" 00:00:00",month.minusMonths(1)+" 00:00:00");
        application(2,month.minusMonths(6)+" 00:00:00",null);
        List<AdminBusinessPeriod> rows=service.dashboard(1,"MONTH").getBusinessRows();
        assertEquals(6,rows.size());assertEquals(month.minusMonths(5),rows.get(0).getPeriodStart().toLocalDate());
        assertEquals(1,rows.get(0).getApprovals());assertEquals(1,rows.get(4).getRevocations());assertEquals(0,rows.get(5).getApprovals());
        assertEquals(100,rows.get(0).getApprovalHeight());
    }
    @Test void weeklyBusinessWindowStartsOnMondayAndUsesSixBuckets() {
        LocalDate monday=today().with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        application(1,monday.minusDays(1)+" 12:00:00",null);application(2,monday.minusWeeks(5)+" 00:00:00",null);
        application(3,monday.minusWeeks(5).minusDays(1)+" 12:00:00",null);
        List<AdminBusinessPeriod> rows=service.dashboard(1,"WEEK").getBusinessRows();
        assertEquals(6,rows.size());assertTrue(rows.stream().allMatch(r->r.getPeriodStart().toLocalDate().getDayOfWeek()==DayOfWeek.MONDAY));
        assertEquals(monday,rows.get(5).getPeriodStart().toLocalDate());assertEquals(1,rows.get(0).getApprovals());assertEquals(1,rows.get(4).getApprovals());
    }
    @Test void recentSignupsAlsoUseTheSuppliedAsOfAndExcludeFutureOrInactiveRows() {
        fixture.jdbc.update("UPDATE tblMember SET created_at=TIMESTAMP '2026-11-03 12:00:01'");
        assertEquals(0,mapper.recentSignups(asOf).stream().mapToLong(AdminDailyCount::getTotal).sum());
        fixture.jdbc.update("UPDATE tblMember SET created_at=TIMESTAMP '2026-11-03 00:00:00' WHERE member_id=2");
        assertEquals(1,mapper.recentSignups(asOf).stream().mapToLong(AdminDailyCount::getTotal).sum());
        fixture.jdbc.update("UPDATE tblMember SET withdrawn_flag='Y' WHERE member_id=2");assertTrue(mapper.recentSignups(asOf).isEmpty());
    }
    @Test void dashboardReadDoesNotAlterBusinessPointOrModerationContracts() {
        String original=fixture.reviews.detail(1,1).getRevision();
        service.dashboard(1,"MONTH");service.dashboard(1,"WEEK");
        assertEquals(original,fixture.reviews.detail(1,1).getRevision());
        assertFalse(fixture.context.getBean(ReviewService.class).isVisibilityConfigured());
        assertEquals(0,fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblPointTransaction",Integer.class));
    }
    @Test void permissionsAreCheckedBeforeDataOrPeriodValidation() {
        assertEquals(403,assertThrows(NoticeProblem.class,()->service.dashboard(2,"MONTH")).getStatus());
        assertEquals(403,assertThrows(NoticeProblem.class,()->service.dashboard(2,"invalid")).getStatus());
        fixture.jdbc.update("UPDATE tblMember SET blocked_flag='Y' WHERE member_id=1");
        assertEquals(403,assertThrows(NoticeProblem.class,()->service.dashboard(1,"MONTH")).getStatus());
    }
    @Test void mvcPeriodIsValidatedAndNoWriteEndpointIsAdded() throws Exception {
        MockHttpSession admin=new MockHttpSession();admin.setAttribute("TEST_MEMBER_ID",1L);
        assertEquals(401,fixture.mvc.perform(get("/admin/dashboard")).andReturn().getResponse().getStatus());
        for(String invalid:List.of("DAY","month","tblMember"))assertEquals(400,fixture.mvc.perform(get("/admin/dashboard").session(admin).param("businessPeriod",invalid)).andReturn().getResponse().getStatus());
        for(String period:List.of("MONTH","WEEK")) {
            org.springframework.test.web.servlet.MvcResult r=fixture.mvc.perform(get("/admin/dashboard").session(admin).param("businessPeriod",period)).andReturn();
            assertEquals(200,r.getResponse().getStatus());assertEquals(period,r.getModelAndView().getModel().get("businessPeriod"));
            assertEquals(6,((List<?>)r.getModelAndView().getModel().get("businessRows")).size());
        }
        assertEquals(405,fixture.mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/admin/dashboard").session(admin)).andReturn().getResponse().getStatus());
    }
    @Test void browserFixtureSeedsValidTimestampsAndKeepsProductionContractsDisabled() {
        fixture.jdbc.update("DELETE FROM tblChatRoom");fixture.jdbc.update("DELETE FROM tblReportCategory");
        DashboardFixtureData.seed(fixture.jdbc);
        AdminDashboardView view=service.dashboard(1,"MONTH");
        assertEquals(1,view.getMetrics().getTodayMessages());assertEquals(1,view.getMetrics().getTodayReports());
        assertEquals(13,view.getReportTotal());assertEquals(2,view.getBusinessRows().stream().mapToLong(AdminBusinessPeriod::getApprovals).sum());
        assertEquals(2,view.getApiSources().stream().mapToLong(AdminApiSourceSummary::getFacilities).sum());
        assertFalse(fixture.context.getBean(ReviewService.class).isRequestConfigured());
    }
    private LocalDate today(){return fixture.jdbc.queryForObject("SELECT SYSDATE FROM dual",Timestamp.class).toLocalDateTime().toLocalDate();}
    @Test void parkingStatusSplitsValidExpiredAndMissingAndListsOldestExpired() {
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (11,'PARKING','유효 주차장')");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (12,'PARKING','만료 주차장')");
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (13,'PARKING','미입력 주차장')");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id) VALUES (21,11)");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id) VALUES (22,12)");
        fixture.jdbc.update("INSERT INTO tblParkingDetail(parking_id,facility_id) VALUES (23,13)");
        fixture.jdbc.update("INSERT INTO tblParkingStatus(parking_status_id,parking_id,input_mode,checked_at,valid_until) VALUES (1,21,'COUNT',DATE '2026-11-01',DATE '2099-01-01')");
        fixture.jdbc.update("INSERT INTO tblParkingStatus(parking_status_id,parking_id,input_mode,checked_at,valid_until) VALUES (2,22,'COUNT',DATE '2026-11-01',DATE '2026-11-01')");
        // 같은 주차장의 더 오래된 현황은 세지 않는다
        fixture.jdbc.update("INSERT INTO tblParkingStatus(parking_status_id,parking_id,input_mode,checked_at,valid_until) VALUES (3,22,'COUNT',DATE '2026-10-01',DATE '2099-01-01')");
        fixture.jdbc.update("INSERT INTO tblBusinessManager(business_manager_id,facility_id,member_id) VALUES (31,13,2)");
        fixture.jdbc.update("INSERT INTO tblBusinessManager(business_manager_id,facility_id,member_id) VALUES (32,11,2)");
        AdminDashboardDto stats=mapper.summary(null);
        assertEquals(1,stats.getParkingValid());assertEquals(1,stats.getParkingExpired());assertEquals(1,stats.getParkingMissing());
        List<AdminStaleParking> stale=service.dashboard(1,"MONTH").getStaleParkings();
        assertEquals(1,stale.size());assertEquals("만료 주차장",stale.get(0).getFacilityName());
        assertTrue(stale.get(0).getAgoText().endsWith("전"));
    }
    @Test void checkFacilitiesCountOnlyNotOpenAndGpsVerifiedCountsTodayReports() {
        fixture.jdbc.update("UPDATE tblFacility SET operation_status='OPEN'");
        assertEquals(0,mapper.summary(null).getCheckFacilities());
        fixture.jdbc.update("UPDATE tblFacility SET operation_status='CLOSED' WHERE facility_id=1");
        assertEquals(1,mapper.summary(null).getCheckFacilities());
        report(1,"2026-11-03 09:00:00");report(2,"2026-11-03 10:00:00");report(3,"2026-11-02 10:00:00");
        fixture.jdbc.update("UPDATE tblMemberReport SET gps_status='VERIFIED' WHERE report_id IN (1,3)");
        assertEquals(2,mapper.metrics(asOf).getTodayReports());assertEquals(1,mapper.metrics(asOf).getTodayGpsVerified());
    }
    private void message(int id,String sent){fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at) VALUES (?,1,2,'UNCONFIRMED','test','dashboard-message-'||?,?)",id,id,Timestamp.valueOf(sent));}
    private void report(int id,String sent){fixture.jdbc.update("INSERT INTO tblMemberReport(report_id,facility_id,report_item_id,report_source,reported_at) VALUES (?,1,1,'UNCONFIRMED',?)",id,Timestamp.valueOf(sent));}
    private void application(int id,String approved,String revoked){fixture.jdbc.update("INSERT INTO tblBusinessApplication(application_id,facility_id,member_id,place_type,approval_status,approved_at,revoked_at) VALUES (?,1,2,'UNCONFIRMED','UNCONFIRMED',?,?)",id,approved==null?null:Timestamp.valueOf(approved),revoked==null?null:Timestamp.valueOf(revoked));}
    private void point(int id,String amount,Long original,String processed){fixture.jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,original_transaction_id,transaction_type,point_amount,balance_after,source_type,request_key,processed_at) VALUES (?,2,?,'UNCONFIRMED',?,0,'UNCONFIRMED','dashboard-point-'||?,?)",id,original,new BigDecimal(amount),id,Timestamp.valueOf(processed));}
    private void sourceFacility(int id,String type,String created){fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name,api_source_type,api_source_id,created_at) VALUES (?,'UNCONFIRMED','API fixture',?,'test-'||?,?)",id,type,id,Timestamp.valueOf(created));}
}
