package com.hankki.app.admin.controller;
import com.hankki.app.common.model.*;
import com.hankki.app.inquiry.service.InquiryService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin/suggestions")
public class AdminInquiryController {
    private final InquiryService service;
    public AdminInquiryController(InquiryService service) { this.service = service; }
    @InitBinder("query") public void bind(WebDataBinder binder) { binder.setAllowedFields("q", "status", "page", "publicFlag", "period"); }
    private static void common(Model model) {
        AdminServiceNoticeController.common(model, "건의 관리"); model.addAttribute("activeMenu", "suggestions");
    }
    @GetMapping({"", "/"})
    public String list(@ModelAttribute("query") AdminPageQuery query, @RequestParam(required=false) Long selectedId, HttpServletRequest request, Model model) {
        AdminPage<com.hankki.app.inquiry.model.InquiryDto> result = service.list(AdminServiceNoticeController.actor(request), query);
        common(model); AdminContentController.page(model, query, result); model.addAttribute("rows", result.getRows());
        long actor = AdminServiceNoticeController.actor(request);
        model.addAttribute("summary", service.summary(actor)); model.addAttribute("publicFlag", query.getPublicFlag());
        if (selectedId == null && !result.getRows().isEmpty()) selectedId = result.getRows().get(0).getInquiryId();
        if (selectedId != null) details(actor, selectedId, model);
        return "admin/inquiry/list";
    }
    @GetMapping("/{id:[0-9]+}")
    public String detail(@PathVariable long id, HttpServletRequest request, Model model) {
        long actor = AdminServiceNoticeController.actor(request);
        details(actor, id, model);
        common(model); return "admin/inquiry/view";
    }
    private void details(long actor, long id, Model model) {
        model.addAttribute("inquiry", service.detail(actor, id)); model.addAttribute("replies", service.replies(actor, id));
        model.addAttribute("replyPolicyConfigured", service.isReplyPolicyConfigured()); model.addAttribute("selectedId", id);
    }
    @PostMapping("/{id:[0-9]+}/reply")
    public String reply(@PathVariable long id, @RequestParam String content, @RequestParam String revision, HttpServletRequest request, RedirectAttributes redirect) {
        service.reply(AdminServiceNoticeController.actor(request), id, content, revision);
        redirect.addFlashAttribute("successMessage", "공식 답변을 저장했습니다."); return "redirect:/admin/suggestions?selectedId=" + id;
    }
}
