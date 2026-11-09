package com.hankki.app.servicenotice.controller;

import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.servicenotice.model.ServiceNoticeDto;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Public, read-only service notices. Visibility is enforced in the mapper queries. */
@Controller
public class PublicNoticeController {
    private static final int PAGE_SIZE = 10;
    private final ServiceNoticeMapper mapper;

    public PublicNoticeController(ServiceNoticeMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping({"/notice", "/notice/", "/notice/list"})
    public String list(@RequestParam(defaultValue = "1") int page, Model model) {
        long total = mapper.countPublic();
        int totalPages = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.max(1, Math.min(page, totalPages));
        long offset = (long) (currentPage - 1) * PAGE_SIZE;
        model.addAttribute("notices", mapper.searchPublic(offset, offset + PAGE_SIZE));
        model.addAttribute("total", total);
        model.addAttribute("page", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("menu", "notice");
        model.addAttribute("pageTitle", "공지사항");
        return "notice/list";
    }

    @GetMapping("/notice/view/{noticeId}")
    public String view(@PathVariable long noticeId, Model model, HttpServletResponse response) {
        ServiceNoticeDto notice = mapper.findPublic(noticeId);
        if (notice == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("notice", null);
        } else {
            model.addAttribute("notice", notice);
            model.addAttribute("newer", mapper.findNewerPublic(notice.getCreatedAt(), noticeId));
            model.addAttribute("older", mapper.findOlderPublic(notice.getCreatedAt(), noticeId));
        }
        model.addAttribute("menu", "notice");
        model.addAttribute("pageTitle", notice == null ? "공지사항" : notice.getTitle());
        return "notice/view";
    }
}
