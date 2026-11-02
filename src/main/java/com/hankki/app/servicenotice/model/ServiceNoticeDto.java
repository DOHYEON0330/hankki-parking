package com.hankki.app.servicenotice.model;

import java.sql.Timestamp;
import lombok.Data;

/** Fields of tblServiceNotice; no restaurant news or preview-only fields. */
@Data
public class ServiceNoticeDto {
    private Long noticeId;
    private Long adminMemberId;
    private String title;
    private String content;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String usableFlag;
    private Long createdBy;
    private Long updatedBy;
}
