package com.hankki.app.auth.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthDto {
    private Long memberId;
    private String loginId;
    private String passwordHash;
    private String nickname;
    private String usableFlag;
    private String blockedFlag;
    private String withdrawnFlag;
}
