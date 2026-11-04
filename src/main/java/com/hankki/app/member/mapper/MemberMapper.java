package com.hankki.app.member.mapper;

import org.apache.ibatis.annotations.Param;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.model.MemberDto;

public interface MemberMapper {
    AuthDto findLoginMember(@Param("loginId") String loginId);
    Long findMemberIdByLoginId(@Param("loginId") String loginId);
    int countLoginId(@Param("loginId") String loginId);
    int countEmail(@Param("email") String email);
    Long nextMemberId();
    int insertMember(MemberDto member);
    MemberDto findMyPageMember(@Param("loginId") String loginId);
}