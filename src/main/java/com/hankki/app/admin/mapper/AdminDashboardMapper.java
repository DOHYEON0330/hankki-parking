package com.hankki.app.admin.mapper;

import com.hankki.app.admin.model.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.hankki.app.admin.model.AdminDailyCount;
import java.util.List;

@Mapper
public interface AdminDashboardMapper {
    AdminDashboardDto summary(@Param("suggestionType") String suggestionType);
    List<AdminDailyCount> recentSignups(@Param("asOf") java.sql.Timestamp asOf);
    AdminDashboardMetrics metrics(@Param("asOf") java.sql.Timestamp asOf);
    List<AdminBusinessPeriod> businessDays(@Param("start") java.sql.Date start,@Param("asOf") java.sql.Timestamp asOf);
    List<AdminReportHour> reportHours(@Param("asOf") java.sql.Timestamp asOf);
    List<AdminApiSourceSummary> apiSources(@Param("asOf") java.sql.Timestamp asOf);

    List<com.hankki.app.admin.model.AdminStaleParking> staleParkings(@Param("asOf") java.sql.Timestamp asOf);
}
