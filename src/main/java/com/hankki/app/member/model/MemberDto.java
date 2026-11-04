package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberDto {
    private Long memberId;
    private String loginId;
    private String passwordHash;
    private String nickname;
    private String memberName;
    private String email;
    private String phone;
    private String profilePath;
    private Long pointBalance;
    private String createdAt;
    private String updatedAt;
}
