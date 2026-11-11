package com.hankki.app.member.model;

import lombok.Data;
import lombok.ToString;

@Data
public class MemberDto {	// DB에서 읽어 온 회원 정보

	private Long memberId;			// 회원 번호
	private String loginId;			// 아이디
	@ToString.Exclude				// 로그에 찍히지 않게 toString에서 뺀다
	private String passwordHash;	// 암호화된 비밀번호
	private String nickname;		// 닉네임
	private String memberName;		// 이름
	private String email;			// 이메일
	private String phone;			// 전화번호
	private String profilePath;		// 프로필 사진 위치
	private String blockedFlag;		// 차단 여부 (Y, N)
	private String withdrawnFlag;	// 탈퇴 여부 (Y, N)
	private Long pointBalance;		// 포인트 잔액
	private Long roleId;			// 역할 번호 (행이 없으면 null이고 일반 회원이다)
	private String createdAt;		// 가입일
	private String updatedAt;		// 최근 수정일 (수정한 적이 없으면 null)

}
