package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberBusinessApplicationDto {
    private Long applicationId;
    private String facilityName;
    private String placeType;
    private String approvalStatus;
    private String createdAt;
    private String reviewNote;
}