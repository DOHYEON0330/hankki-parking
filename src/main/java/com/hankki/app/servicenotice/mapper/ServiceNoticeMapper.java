package com.hankki.app.servicenotice.mapper;

import com.hankki.app.servicenotice.model.ServiceNoticeQuery;
import com.hankki.app.servicenotice.model.ServiceNoticeDto;
import java.util.List;
import java.sql.Timestamp;
import org.apache.ibatis.annotations.Param;

@org.apache.ibatis.annotations.Mapper
public interface ServiceNoticeMapper {
    long nextNoticeId();
    int countAuthorizedAdmin(@Param("memberId") long memberId, @Param("roleId") long roleId);
    long count(@Param("query") ServiceNoticeQuery query);
    List<ServiceNoticeDto> search(@Param("query") ServiceNoticeQuery query, @Param("offset") long offset, @Param("end") long end);
    long countPublic();
    List<ServiceNoticeDto> searchPublic(@Param("offset") long offset, @Param("end") long end);
    ServiceNoticeDto findPublic(@Param("id") long id);
    ServiceNoticeDto findNewerPublic(@Param("createdAt") Timestamp createdAt, @Param("id") long id);
    ServiceNoticeDto findOlderPublic(@Param("createdAt") Timestamp createdAt, @Param("id") long id);
    ServiceNoticeDto find(@Param("id") long id);
    ServiceNoticeDto lock(@Param("id") long id);
    int insert(ServiceNoticeDto notice);
    int update(ServiceNoticeDto notice);
    int updateVisibility(ServiceNoticeDto notice);
}
