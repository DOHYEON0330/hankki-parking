package com.hankki.app.member.model;

import lombok.Data;
import lombok.ToString;

@Data
public class MemberJoinRequest {
	
	private String loginId;		// 아이디
	@ToString.Exclude			// 로그에 찍히지 않게 toString에서 뺀다
	private String password;	// 비밀번호(암호화 전 값)
	private String nickname;	// 닉네임
	private String memberName;	// 이름
	private String email;		// 이메일
	private String phone;		// 전화번호

}
