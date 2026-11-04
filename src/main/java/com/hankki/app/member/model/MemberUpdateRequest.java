package com.hankki.app.member.model;

import lombok.Data;
import lombok.ToString;

@Data
public class MemberUpdateRequest {	// 내 정보에서 바꿀 수 있는 값만 받는다 (아이디, 역할, 차단, 포인트는 칸이 없어서 바뀌지 않는다)

	private String nickname;		// 닉네임
	private String memberName;		// 이름
	private String email;			// 이메일
	private String phone;			// 전화번호
	@ToString.Exclude				// 로그에 찍히지 않게 toString에서 뺀다
	private String password;		// 새 비밀번호 (비워 두면 바꾸지 않는다)
	private boolean deletePhoto;	// 프로필 사진을 지울지
	private String profilePath;		// 프로필 사진 위치 (폼 값이 아니라 저장한 뒤 서버가 넣는다)

}
