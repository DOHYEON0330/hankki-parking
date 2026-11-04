package com.hankki.app.member.service;

import java.util.Locale;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MyPageDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberMapper memberMapper;
    private final MyPageMapper myPageMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ProfileImageStorageService profileImageStorageService;

    @Transactional
    public void register(MemberJoinRequest form, MultipartFile profileImage) {
        String loginId = form.getLoginId().trim().toLowerCase(Locale.ROOT);
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);

        if (memberMapper.countLoginId(loginId) > 0) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        if (memberMapper.countEmail(email) > 0) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }

        MemberDto member = new MemberDto();
        member.setMemberId(memberMapper.nextMemberId());
        member.setLoginId(loginId);
        member.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        member.setNickname(form.getNickname().trim());
        member.setMemberName(form.getMemberName().trim());
        member.setEmail(email);
        member.setPhone(form.getPhone().trim());

        String profilePath = profileImageStorageService.store(profileImage);
        member.setProfilePath(profilePath);
        try {
            memberMapper.insertMember(member);
        } catch (RuntimeException ex) {
            profileImageStorageService.delete(profilePath);
            throw ex;
        }
    }

    public boolean isLoginIdAvailable(String loginId) {
        return memberMapper.countLoginId(loginId.trim()) == 0;
    }

    public MyPageDto findMyPage(String loginId) {
        MemberDto member = memberMapper.findMyPageMember(loginId);
        if (member == null) return null;

        MyPageDto page = new MyPageDto();
        page.setMember(member);
        page.setActivity(myPageMapper.findActivitySummary(member.getMemberId()));
        page.setPointSummary(myPageMapper.findPointSummary(member.getMemberId()));
        page.setPointTransactions(myPageMapper.findPointTransactions(member.getMemberId()));
        page.setApplications(myPageMapper.findBusinessApplications(member.getMemberId()));
        return page;
    }
}
