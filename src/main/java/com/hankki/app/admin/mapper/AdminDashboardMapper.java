package com.hankki.app.admin.mapper;

import com.hankki.app.admin.model.AdminDashboardDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.hankki.app.admin.model.AdminDailyCount;
import java.util.List;

@Mapper
public interface AdminDashboardMapper {
    AdminDashboardDto summary(@Param("suggestionType") String suggestionType);
    List<AdminDailyCount> recentSignups();
}
