package com.hankki.app.auth.model;

import java.io.Serializable;

import com.hankki.app.member.model.MemberDto;

import lombok.Data;

@Data
public class AuthDto implements Serializable {	// 세션에 저장하는 화면용 로그인 정보

	private static final long serialVersionUID = 1L;

	public static final String SESSION_AUTH = "auth";			// 화면용 로그인 정보의 세션 키
	public static final String SESSION_MEMBER_ID = "memberId";	// 회원 번호(Long)의 세션 키. 관리자 화면도 이 값을 읽는다

	private String id;			// 아이디
	private String nickname;	// 닉네임
	private String profilePath;	// 프로필 사진 위치
	private String role;		// member, food, park, admin
	private boolean blocked;	// 차단 여부

	public static AuthDto from(MemberDto member) {	// DB의 회원 정보로 세션 값을 만든다
		AuthDto auth = new AuthDto();
		auth.setId(member.getLoginId());
		auth.setNickname(member.getNickname());
		auth.setProfilePath(member.getProfilePath());
		auth.setRole(roleName(member.getRoleId()));
		auth.setBlocked("Y".equals(member.getBlockedFlag()));
		return auth;
	}

	private static String roleName(Long roleId) {	// 역할 번호를 화면에서 쓰는 이름으로 바꾼다
		if (roleId == null) return "member";		// tblAuth 행이 없으면 일반 회원
		if (roleId == 2L) return "food";			// 음식점 업체
		if (roleId == 3L) return "park";			// 주차장 업체
		if (roleId == 4L) return "admin";			// 서비스 관리자
		return "member";
	}

}
