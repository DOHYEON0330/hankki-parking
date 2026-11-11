package com.hankki.app.member.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MemberUpdateRequest;

@Mapper			// SQL을 부르는 Mapper라는 표시
public interface MemberMapper {

	int insertMember(MemberJoinRequest request);	// 회원 한 명을 저장하고, 저장된 줄 수를 돌려준다
	int countActiveNickname(@Param("nickname") String nickname, @Param("exceptMemberId") Long exceptMemberId);	// 쓰는 회원 중 같은 닉네임 수
	int countByLoginId(String loginId);				// 같은 아이디를 가진 회원 수를 돌려준다
	int countByEmail(@Param("email") String email, @Param("exceptMemberId") Long exceptMemberId);	// 같은 이메일을 가진 회원 수를 돌려준다
	MemberDto selectByLoginId(String loginId);		// 로그인할 회원을 아이디로 찾는다
	MemberDto selectById(Long memberId);			// 회원 번호로 현재 회원 정보를 찾는다
	int updateMember(@Param("memberId") Long memberId, @Param("request") MemberUpdateRequest request);	// 본인 정보를 바꾸고, 바뀐 줄 수를 돌려준다
	int withdrawMember(Long memberId);				// 탈퇴 상태로 바꾸고, 바뀐 줄 수를 돌려준다

}
