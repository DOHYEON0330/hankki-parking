package com.hankki.app.inquiry.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import com.hankki.app.inquiry.model.InquiryDto;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.service.InquiryService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;

    @GetMapping("/suggestion/write")
    public String writeForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        model.addAttribute("activeMenu", "suggestion");
        model.addAttribute("inquiryForm", new InquiryWriteRequest());
        return "inquiry/write";
    }

    @PostMapping("/suggestion/write")
    public String write(@ModelAttribute("inquiryForm") InquiryWriteRequest form,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        try {
            Long inquiryId = inquiryService.createInquiry(principal.getName(), form);
            redirectAttributes.addFlashAttribute("writeSuccess", "건의를 등록했습니다.");
            return "redirect:/suggestion/view/" + inquiryId;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("activeMenu", "suggestion");
            model.addAttribute("errorMessage", ex.getMessage());
            return "inquiry/write";
        } catch (IllegalStateException ex) {
            model.addAttribute("activeMenu", "suggestion");
            model.addAttribute("errorMessage", "건의를 저장하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            return "inquiry/write";
        }
    }

    @GetMapping({"/suggestion", "/suggestion/list", "/inquiry", "/inquiry/list"})
    public String list(Principal principal, Model model) {
        String loginId = principal == null ? null : principal.getName();
        model.addAttribute("activeMenu", "suggestion");
        model.addAttribute("inquiries", inquiryService.findVisibleInquiries(loginId));
        return "inquiry/list";
    }

    @GetMapping({"/suggestion/view/{inquiryId}", "/inquiry/view/{inquiryId}"})
    public String view(@PathVariable Long inquiryId, Principal principal, Model model) {
        String loginId = principal == null ? null : principal.getName();
        InquiryDto inquiry = inquiryService.findVisibleInquiry(inquiryId, loginId);
        if (inquiry == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "건의를 찾을 수 없습니다.");
        }

        model.addAttribute("activeMenu", "suggestion");
        model.addAttribute("inquiry", inquiry);
        return "inquiry/view";
    }
}
