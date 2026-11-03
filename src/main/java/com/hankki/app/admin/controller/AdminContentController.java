package com.hankki.app.admin.controller;
import com.hankki.app.common.model.*;
import com.hankki.app.review.service.ReviewService;
import com.hankki.app.review.model.ReviewDto;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin/reviews")
public class AdminContentController {
    private final ReviewService service;
    public AdminContentController(ReviewService service) { this.service = service; }
    @InitBinder("query") public void bind(WebDataBinder binder) { binder.setAllowedFields("q", "status", "page"); }
    @GetMapping({"", "/"})
    public String list(@ModelAttribute("query") AdminPageQuery query, HttpServletRequest request, Model model) {
        AdminPage<?> result = service.list(AdminServiceNoticeController.actor(request), query);
        common(model, "콘텐츠 관리"); page(model, query, result); model.addAttribute("summary", service.summary(AdminServiceNoticeController.actor(request))); model.addAttribute("reviewRows", result.getRows());
        return "admin/content/review-list";
    }
    @GetMapping("/{reviewId:[0-9]+}")
    public String detail(@PathVariable("reviewId") long id, HttpServletRequest request, Model model) {
        long actor=AdminServiceNoticeController.actor(request);
        ReviewDto review=service.detail(actor,id);
        model.addAttribute("review",review);
        model.addAttribute("rating",service.rating(actor,review.getFacilityId()));
        model.addAttribute("reviewVisibilityConfigured",service.isVisibilityConfigured());
        common(model, "콘텐츠 상세"); return "admin/content/review-view";
    }
    @PostMapping("/{reviewId:[0-9]+}/visibility")
    public String visibility(@PathVariable("reviewId") long id,@RequestParam String hidden,
            @RequestParam(defaultValue="") String reason,@RequestParam String revision,HttpServletRequest request,RedirectAttributes redirect) {
        service.visibility(AdminServiceNoticeController.actor(request),id,hidden,reason,revision);
        redirect.addFlashAttribute("successMessage","리뷰 공개 상태를 변경했습니다. 원문과 별점은 보존됩니다.");
        return "redirect:/admin/reviews/"+id;
    }
    static void common(Model model, String title) {
        AdminServiceNoticeController.common(model, title); model.addAttribute("activeMenu", "reviews");
    }
    static void page(Model model, AdminPageQuery query, AdminPage<?> page) {
        model.addAttribute("q", query.getQ()); model.addAttribute("status", query.getStatus());
        model.addAttribute("page", page.getPage()); model.addAttribute("total", page.getTotal()); model.addAttribute("totalPages", page.getTotalPages());
        int start = ((page.getPage() - 1) / 5) * 5 + 1;
        model.addAttribute("pageStart", start); model.addAttribute("pageEnd", Math.min((long) start + 4, page.getTotalPages()));
    }
}
