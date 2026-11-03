package com.hankki.app.admin.controller;
import com.hankki.app.common.model.*;
import com.hankki.app.review.model.ReviewActionRequestDto;
import com.hankki.app.review.service.ReviewService;
import com.hankki.app.servicenotice.service.NoticeProblem;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin/reviews/requests")
public class AdminReviewActionRequestController {
    private final ReviewService service;
    public AdminReviewActionRequestController(ReviewService service) { this.service = service; }
    @InitBinder("query") public void bind(WebDataBinder binder) { binder.setAllowedFields("q", "status", "page"); }
    @GetMapping({"", "/"})
    public String list(@ModelAttribute("query") AdminPageQuery query, HttpServletRequest request, Model model) {
        AdminPage<?> result = service.requests(AdminServiceNoticeController.actor(request), query);
        AdminContentController.common(model, "콘텐츠 관리"); AdminContentController.page(model, query, result);
        model.addAttribute("summary", service.summary(AdminServiceNoticeController.actor(request)));
        model.addAttribute("requestRows", result.getRows()); return "admin/review-action/list";
    }
    @GetMapping("/{requestId:[0-9]+}")
    public String detail(@PathVariable("requestId") long id, HttpServletRequest request, Model model) {
        long actor = AdminServiceNoticeController.actor(request);
        ReviewActionRequestDto row = service.request(actor, id); model.addAttribute("actionRequest", row);
        model.addAttribute("reviewRequestConfigured",service.isRequestConfigured());
        if (row.getReviewId() != null) {
            try { model.addAttribute("review", service.detail(actor, row.getReviewId())); }
            catch (NoticeProblem e) { if (e.getStatus() != 404) throw e; }
        }
        AdminContentController.common(model, "업체 리뷰 요청 상세"); return "admin/review-action/view";
    }
    @PostMapping("/{requestId:[0-9]+}/decision")
    public String decision(@PathVariable("requestId") long id,@RequestParam String decision,@RequestParam String note,
            @RequestParam String revision,@RequestParam String reviewRevision,HttpServletRequest request,RedirectAttributes redirect) {
        service.process(AdminServiceNoticeController.actor(request),id,decision,note,revision,reviewRevision);
        redirect.addFlashAttribute("successMessage","업체 요청 처리 결과를 저장했습니다. 리뷰 원문은 보존됩니다.");
        return "redirect:/admin/reviews/requests/"+id;
    }
}
