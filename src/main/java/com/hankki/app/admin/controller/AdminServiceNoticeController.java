package com.hankki.app.admin.controller;

import com.hankki.app.servicenotice.model.*;
import com.hankki.app.admin.security.AdminNoticeInterceptor;
import com.hankki.app.admin.security.AdminSubmissionTokens;
import com.hankki.app.servicenotice.service.*;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/notices")
public class AdminServiceNoticeController {
    private final ServiceNoticeService service;
    public AdminServiceNoticeController(ServiceNoticeService service) { this.service = service; }

    @InitBinder("form") public void bindForm(WebDataBinder binder) {
        binder.setAllowedFields("title", "content", "usableFlag", "revision", "submissionToken");
    }
    @InitBinder("query") public void bindQuery(WebDataBinder binder) {
        binder.setAllowedFields("q", "status", "page");
    }
    @GetMapping({"", "/"})
    public String list(@ModelAttribute("query") ServiceNoticeQuery query, HttpServletRequest request, Model model) {
        ServiceNoticePage result = service.list(actor(request), query);
        common(model, "공지사항 관리");
        model.addAttribute("notices", result.getNotices());
        model.addAttribute("total", result.getTotal());
        model.addAttribute("page", result.getPage());
        model.addAttribute("totalPages", result.getTotalPages());
        int start = ((result.getPage() - 1) / 5) * 5 + 1;
        model.addAttribute("pageStart", start);
        model.addAttribute("pageEnd", Math.min((long) start + 4, result.getTotalPages()));
        return "admin/servicenotice/list";
    }
    @GetMapping("/new")
    public String createForm(HttpServletRequest request, Model model) {
        service.authorize(actor(request));
        common(model, "공지사항 등록");
        model.addAttribute("noticeCreationConfigured", service.isCreationConfigured());
        ServiceNoticeWriteRequest form = new ServiceNoticeWriteRequest();
        form.setSubmissionToken(AdminSubmissionTokens.issue(request.getSession(false), actor(request)));
        model.addAttribute("form", form);
        model.addAttribute("editing", false);
        return "admin/servicenotice/write";
    }
    @GetMapping("/{id:[0-9]+}")
    public String detail(@PathVariable("id") long id, HttpServletRequest request, Model model) {
        ServiceNoticeDto notice = service.detail(actor(request), id);
        common(model, "공지사항 상세");
        model.addAttribute("notice", notice);
        model.addAttribute("revision", NoticeRevision.of(notice));
        return "admin/servicenotice/view";
    }
    @GetMapping("/{id:[0-9]+}/edit")
    public String editForm(@PathVariable("id") long id, HttpServletRequest request, Model model) {
        ServiceNoticeDto notice = service.detail(actor(request), id);
        ServiceNoticeWriteRequest form = new ServiceNoticeWriteRequest();
        form.setTitle(notice.getTitle()); form.setContent(notice.getContent());
        form.setUsableFlag(notice.getUsableFlag()); form.setRevision(NoticeRevision.of(notice));
        common(model, "공지사항 수정");
        model.addAttribute("form", form); model.addAttribute("noticeId", id);
        model.addAttribute("editing", true);
        return "admin/servicenotice/edit";
    }
    @PostMapping({"", "/"})
    public String create(@ModelAttribute("form") ServiceNoticeWriteRequest form, HttpServletRequest request,
                         HttpServletResponse response, Model model, RedirectAttributes redirect) {
        service.authorize(actor(request));
        model.addAttribute("noticeCreationConfigured", service.isCreationConfigured());
        if (invalid(form, false, null, response, model)) return "admin/servicenotice/write";
        long id = AdminSubmissionTokens.execute(request.getSession(false), actor(request), form.getSubmissionToken(), () -> service.create(actor(request), form));
        redirect.addFlashAttribute("successMessage", "공지사항을 저장했습니다.");
        return "redirect:/admin/notices/" + id;
    }
    @PostMapping("/{id:[0-9]+}")
    public String update(@PathVariable("id") long id, @ModelAttribute("form") ServiceNoticeWriteRequest form,
                         HttpServletRequest request, HttpServletResponse response, Model model, RedirectAttributes redirect) {
        service.authorize(actor(request));
        if (invalid(form, true, id, response, model)) return "admin/servicenotice/edit";
        service.update(actor(request), id, form);
        redirect.addFlashAttribute("successMessage", "공지사항을 수정했습니다.");
        return "redirect:/admin/notices/" + id;
    }
    @PostMapping("/{id:[0-9]+}/visibility")
    public String visibility(@PathVariable("id") long id, @RequestParam("usableFlag") String flag,
                             @RequestParam("revision") String revision, HttpServletRequest request, RedirectAttributes redirect) {
        service.visibility(actor(request), id, flag, revision);
        redirect.addFlashAttribute("successMessage", "Y".equals(flag) ? "공지사항을 사용 상태로 변경했습니다." : "공지사항을 숨겼습니다. 원문은 보존됩니다.");
        return "redirect:/admin/notices/" + id;
    }
    private static boolean invalid(ServiceNoticeWriteRequest form, boolean editing, Long id, HttpServletResponse response, Model model) {
        Map<String, String> errors = form.validate();
        if (errors.isEmpty()) return false;
        response.setStatus(400);
        common(model, editing ? "공지사항 수정" : "공지사항 등록");
        model.addAttribute("errors", errors); model.addAttribute("editing", editing); model.addAttribute("noticeId", id);
        return true;
    }
    static long actor(HttpServletRequest request) { return (Long) request.getAttribute(AdminNoticeInterceptor.MEMBER); }
    static void common(Model model, String title) {
        model.addAttribute("pageTitle", title); model.addAttribute("activeMenu", "notices");
        model.addAttribute("preview", false); model.addAttribute("dbConnected", true);
    }
}
