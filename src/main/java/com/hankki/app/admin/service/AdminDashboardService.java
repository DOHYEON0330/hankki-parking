package com.hankki.app.admin.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.admin.mapper.AdminDashboardMapper;
import com.hankki.app.admin.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.env.Environment;
import com.hankki.app.admin.model.AdminDailyCount;
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {
    private final AdminDashboardMapper mapper;
    private final AdminAuthorization auth;
    private final String suggestionType;
    public AdminDashboardService(AdminDashboardMapper mapper, AdminAuthorization auth, Environment env) {
        this.mapper = mapper; this.auth = auth;
        String type = env.getProperty("ADMIN_SUGGESTION_TYPE"); this.suggestionType = type == null || type.isBlank() ? null : type;
    }
    public AdminDashboardDto summary(long actor) { auth.requireAdmin(actor); return mapper.summary(suggestionType); }
    public List<AdminDailyCount> recentSignups(long actor) {
        auth.requireAdmin(actor);
        return signups(mapper.summary(suggestionType).getGeneratedAt());
    }
    private List<AdminDailyCount> signups(Timestamp asOf) {
        LocalDate today=asOf.toLocalDateTime().toLocalDate();
        Map<LocalDate,Long> counts = new HashMap<>();
        mapper.recentSignups(asOf).forEach(day -> counts.put(day.getDayDate().toLocalDate(), day.getTotal()));
        List<AdminDailyCount> days = new ArrayList<>();
        long maximum = Math.max(1, counts.values().stream().mapToLong(Long::longValue).max().orElse(0));
        for(int offset=6;offset>=0;offset--) {
            LocalDate date=today.minusDays(offset); AdminDailyCount day=new AdminDailyCount();
            day.setDayDate(Date.valueOf(date)); day.setTotal(counts.getOrDefault(date,0L));
            day.setHeight((int)Math.round(100.0 * day.getTotal()/maximum)); days.add(day);
        }
        return days;
    }
    public AdminDashboardView dashboard(long actor,String period) {
        auth.requireAdmin(actor);
        if(!Set.of("MONTH","WEEK").contains(period==null?"":period)) throw new IllegalArgumentException("월별 또는 주별을 선택해 주세요.");
        AdminDashboardView view=new AdminDashboardView();view.setBusinessPeriod(period);
        view.setStats(mapper.summary(suggestionType));
        Timestamp asOf=view.getStats().getGeneratedAt();
        view.setSignups(signups(asOf));view.setMetrics(mapper.metrics(asOf));
        view.setBusinessRows(business(period,asOf));
        view.setReportHeatmap(heatmap(asOf));
        view.setReportTotal(view.getReportHeatmap().stream().flatMap(List::stream).mapToLong(AdminReportHour::getTotal).sum());
        Map<String,AdminApiSourceSummary> sources=new HashMap<>();
        mapper.apiSources(asOf).forEach(row->sources.put(row.getSourceType(),row));
        List<AdminApiSourceSummary> rows=new ArrayList<>();
        for(String source:List.of("RESTAURANT_API","PARKING_API")) {
            AdminApiSourceSummary row=sources.get(source);
            if(row==null){row=new AdminApiSourceSummary();row.setSourceType(source);}rows.add(row);
        }
        view.setApiSources(rows);
        view.setStaleParkings(staleParkings(asOf));
        return view;
    }
    private List<AdminBusinessPeriod> business(String period,Timestamp asOf) {
        boolean weekly="WEEK".equals(period);
        LocalDate today=asOf.toLocalDateTime().toLocalDate();
        LocalDate current=bucket(today,weekly),start=weekly?current.minusWeeks(5):current.minusMonths(5);
        Map<LocalDate,AdminBusinessPeriod> periods=new LinkedHashMap<>();
        for(int i=0;i<6;i++) {
            LocalDate day=weekly?start.plusWeeks(i):start.plusMonths(i);
            AdminBusinessPeriod row=new AdminBusinessPeriod();row.setPeriodStart(Date.valueOf(day));periods.put(day,row);
        }
        for(AdminBusinessPeriod day:mapper.businessDays(Date.valueOf(start),asOf)) {
            AdminBusinessPeriod row=periods.get(bucket(day.getPeriodStart().toLocalDate(),weekly));
            if(row!=null){row.setApprovals(row.getApprovals()+day.getApprovals());row.setRevocations(row.getRevocations()+day.getRevocations());}
        }
        long max=periods.values().stream().mapToLong(row->Math.max(row.getApprovals(),row.getRevocations())).max().orElse(0);
        for(AdminBusinessPeriod row:periods.values()) {
            row.setApprovalHeight(height(row.getApprovals(),max));row.setRevocationHeight(height(row.getRevocations(),max));
        }
        return new ArrayList<>(periods.values());
    }
    // 마지막 현황이 오래된 주차장 5곳. 몇 분 전인지는 DB 기준 시각으로 계산한다
    private List<com.hankki.app.admin.model.AdminStaleParking> staleParkings(Timestamp asOf) {
        List<com.hankki.app.admin.model.AdminStaleParking> rows=mapper.staleParkings(asOf);
        for(com.hankki.app.admin.model.AdminStaleParking row:rows) {
            if(row.getStatusTime()==null) { row.setAgoText("갱신 기록 없음"); continue; }
            long minutes=Math.max(0,(asOf.getTime()-row.getStatusTime().getTime())/60000);
            row.setMinutesAgo(minutes);
            row.setAgoText(minutes<60 ? minutes+"분 전" : minutes<1440 ? (minutes/60)+"시간 전" : (minutes/1440)+"일 전");
        }
        return rows;
    }
    private static LocalDate bucket(LocalDate day,boolean weekly) {
        return weekly?day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)):day.withDayOfMonth(1);
    }
    private static int height(long count,long max) {return max==0?0:(int)Math.round(100.0*count/max);}
    private List<List<AdminReportHour>> heatmap(Timestamp asOf) {
        List<List<AdminReportHour>> rows=new ArrayList<>();String[] labels={"월","화","수","목","금","토","일"};
        for(String label:labels) {
            List<AdminReportHour> hours=new ArrayList<>();
            for(int hour=0;hour<24;hour++){AdminReportHour cell=new AdminReportHour();cell.setHourOfDay(hour);cell.setDayLabel(label);hours.add(cell);}
            rows.add(hours);
        }
        for(AdminReportHour fact:mapper.reportHours(asOf)) {
            AdminReportHour cell=rows.get(fact.getEventDay().toLocalDate().getDayOfWeek().getValue()-1).get(fact.getHourOfDay());
            cell.setTotal(cell.getTotal()+fact.getTotal());
        }
        long max=rows.stream().flatMap(List::stream).mapToLong(AdminReportHour::getTotal).max().orElse(0);
        rows.stream().flatMap(List::stream).forEach(cell->cell.setLevel(cell.getTotal()==0?0:Math.max(1,(int)Math.ceil(5.0*cell.getTotal()/max))));
        return rows;
    }
}
