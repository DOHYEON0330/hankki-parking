package com.hankki.app.member.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberJoinRequest {
    private String loginId;
    private String password;
    private String passwordConfirm;
    private String nickname;
    private String memberName;
    private String email;
    private String phone;
    private String termsAccepted;
}
