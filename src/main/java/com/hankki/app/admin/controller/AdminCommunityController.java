package com.hankki.app.admin.controller;
import com.hankki.app.common.model.*;
import com.hankki.app.post.service.PostService;
import com.hankki.app.review.service.ReviewService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/admin/community")
public class AdminCommunityController {
    private final PostService service;
    private final ReviewService reviews;
    public AdminCommunityController(PostService service, ReviewService reviews) { this.service = service; this.reviews = reviews; }
    @InitBinder("query") public void bind(WebDataBinder binder) { binder.setAllowedFields("q", "status", "page", "postId"); }
    private static boolean comments(String kind) {
        if (!"posts".equals(kind) && !"comments".equals(kind)) throw new IllegalArgumentException("올바른 콘텐츠 종류를 선택해 주세요.");
        return "comments".equals(kind);
    }
    private static void common(Model model, String kind) {
        AdminServiceNoticeController.common(model, "콘텐츠 관리"); model.addAttribute("activeMenu", "community"); model.addAttribute("kind", kind);
    }
    @GetMapping({"", "/"})
    public String list(@RequestParam(defaultValue="posts") String kind, @ModelAttribute("query") AdminPageQuery query, HttpServletRequest request, Model model) {
        AdminPage<?> result = service.list(AdminServiceNoticeController.actor(request), query, comments(kind));
        common(model, kind); AdminContentController.page(model, query, result); model.addAttribute("rows", result.getRows()); model.addAttribute("postId", query.getPostId());
        model.addAttribute("summary", reviews.summary(AdminServiceNoticeController.actor(request)));
        return "admin/content/post-list";
    }
    @GetMapping("/{kind:posts|comments}/{id:[0-9]+}")
    public String detail(@PathVariable String kind, @PathVariable long id, HttpServletRequest request, Model model) {
        model.addAttribute("row", service.detail(AdminServiceNoticeController.actor(request), id, comments(kind)));
        if (!comments(kind)) {
            AdminPage<?> comments = service.comments(AdminServiceNoticeController.actor(request), id);
            model.addAttribute("comments", comments.getRows()); model.addAttribute("commentsTotal", comments.getTotal());
        }
        common(model, kind); model.addAttribute("pageTitle", "콘텐츠 상세"); return "admin/content/post-view";
    }
    @PostMapping("/{kind:posts|comments}/{id:[0-9]+}/visibility")
    public String visibility(@PathVariable String kind, @PathVariable long id, @RequestParam String hidden,
            @RequestParam(defaultValue="") String reason, @RequestParam String revision, HttpServletRequest request, RedirectAttributes redirect) {
        service.visibility(AdminServiceNoticeController.actor(request), id, comments(kind), hidden, reason, revision);
        redirect.addFlashAttribute("successMessage", "콘텐츠 공개 상태를 변경했습니다. 원문은 보존됩니다.");
        return "redirect:/admin/community/" + kind + "/" + id;
    }
}
