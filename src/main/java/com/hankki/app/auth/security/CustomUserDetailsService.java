package com.hankki.app.auth.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.auth.model.AuthDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberMapper memberMapper;

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        AuthDto member = memberMapper.findLoginMember(loginId);
        if (member == null
                || !"Y".equals(member.getUsableFlag())
                || !"N".equals(member.getBlockedFlag())
                || !"N".equals(member.getWithdrawnFlag())) {
            throw new UsernameNotFoundException("사용할 수 없는 계정입니다.");
        }

        return User.withUsername(member.getLoginId())
                .password(member.getPasswordHash())
                .authorities("ROLE_USER")
                .build();
    }
}
