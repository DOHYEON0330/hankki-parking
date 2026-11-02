package com.hankki.app.admin.service;

import com.hankki.app.admin.security.AdminAuthorization;
import com.hankki.app.admin.mapper.AdminDashboardMapper;
import com.hankki.app.admin.model.AdminDashboardDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.env.Environment;
import com.hankki.app.admin.model.AdminDailyCount;
import java.time.LocalDate;
import java.sql.Date;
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
        LocalDate today = mapper.summary(suggestionType).getGeneratedAt().toLocalDateTime().toLocalDate();
        Map<LocalDate,Long> counts = new HashMap<>();
        mapper.recentSignups().forEach(day -> counts.put(day.getDayDate().toLocalDate(), day.getTotal()));
        List<AdminDailyCount> days = new ArrayList<>();
        long maximum = Math.max(1, counts.values().stream().mapToLong(Long::longValue).max().orElse(0));
        for(int offset=6;offset>=0;offset--) {
            LocalDate date=today.minusDays(offset); AdminDailyCount day=new AdminDailyCount();
            day.setDayDate(Date.valueOf(date)); day.setTotal(counts.getOrDefault(date,0L));
            day.setHeight((int)Math.round(100.0 * day.getTotal()/maximum)); days.add(day);
        }
        return days;
    }
}
