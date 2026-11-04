package com.hankki.app.member.controller;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MyPageDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MemberController {
    private static final Pattern LOGIN_ID = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+() \\-]{7,30}$");

    private final MemberService memberService;
    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("activeMenu", "");
        model.addAttribute("signupForm", new MemberJoinRequest());
        model.addAttribute("registered", false);
        return "member/join";
    }

    @GetMapping("/signup/check-id")
    @ResponseBody
    public Map<String, Object> checkLoginId(@RequestParam("loginId") String loginId) {
        Map<String, Object> response = new LinkedHashMap<>();
        boolean valid = loginId != null && LOGIN_ID.matcher(loginId.trim()).matches();
        response.put("valid", valid);
        response.put("available", valid && memberService.isLoginIdAvailable(loginId));
        return response;
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute("signupForm") MemberJoinRequest form,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            Model model) {
        String error = validate(form);
        if (error != null) {
            model.addAttribute("activeMenu", "");
            model.addAttribute("errorMessage", error);
            model.addAttribute("registered", false);
            return "member/join";
        }

        try {
            memberService.register(form, profileImage);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException | DataIntegrityViolationException ex) {
            model.addAttribute("activeMenu", "");
            model.addAttribute("errorMessage", ex instanceof IllegalArgumentException
                    ? ex.getMessage() : "아이디 또는 이메일이 이미 등록되어 있습니다.");
            model.addAttribute("registered", false);
            return "member/join";
        } catch (IllegalStateException ex) {
            model.addAttribute("activeMenu", "");
            model.addAttribute("errorMessage", "프로필 사진을 저장하지 못했습니다. 사진 없이 다시 시도해 주세요.");
            model.addAttribute("registered", false);
            return "member/join";
        }
    }


    @GetMapping("/mypage")
    public String myPage(Principal principal,
            @RequestParam(value = "tab", defaultValue = "info") String requestedTab,
            Model model) {
        if (principal == null) return "redirect:/login";
        String[] tabs = { "info", "activity", "point", "apply", "withdraw" };
        String tab = Arrays.asList(tabs).contains(requestedTab) ? requestedTab : "info";
        MyPageDto myPage = memberService.findMyPage(principal.getName());
        if (myPage == null) return "redirect:/login";

        model.addAttribute("activeMenu", "mypage");
        model.addAttribute("activeTab", tab);
        model.addAttribute("myPage", myPage);
        return "member/mypage";
    }

    private String validate(MemberJoinRequest form) {
        if (form.getLoginId() == null || !LOGIN_ID.matcher(form.getLoginId().trim()).matches()) {
            return "아이디는 영문, 숫자, 밑줄을 사용해 4~20자로 입력해 주세요.";
        }
        if (form.getPassword() == null || form.getPassword().length() < 8
                || form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            return "비밀번호는 8자 이상이며 한글 포함 72바이트 이내로 입력해 주세요.";
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            return "비밀번호 확인이 일치하지 않습니다.";
        }
        if (form.getNickname() == null || form.getNickname().trim().length() < 2
                || form.getNickname().trim().length() > 20
                || utf8Length(form.getNickname().trim()) > 50) {
            return "닉네임은 2~20자, 최대 50바이트로 입력해 주세요.";
        }
        if (form.getMemberName() == null || form.getMemberName().trim().isEmpty()
                || utf8Length(form.getMemberName().trim()) > 50) {
            return "이름은 최대 50바이트로 입력해 주세요.";
        }
        if (form.getEmail() == null || form.getEmail().trim().length() > 254
                || utf8Length(form.getEmail().trim()) > 254
                || !EMAIL.matcher(form.getEmail().trim()).matches()) {
            return "올바른 이메일 주소를 입력해 주세요.";
        }
        if (form.getPhone() == null || form.getPhone().trim().isEmpty()
                || !PHONE.matcher(form.getPhone().trim()).matches()
                || utf8Length(form.getPhone().trim()) > 30) {
            return "전화번호는 숫자와 +, -, 괄호만 사용해 입력해 주세요.";
        }
        if (!"Y".equals(form.getTermsAccepted())) {
            return "이용약관과 개인정보 처리 안내에 동의해 주세요.";
        }
        return null;
    }

    private int utf8Length(String value) {
        return value.getBytes(StandardCharsets.UTF_8).length;
    }
}
