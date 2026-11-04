package com.hankki.app.post.controller;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.post.model.PostDto;
import com.hankki.app.post.model.CommentDto;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.service.PostService;

import javax.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PostController {
    private static final String VIEWED_POSTS_SESSION_KEY = "postViewedPosts";
    private final PostService postService;

    @GetMapping("/community/write")
    public String writeForm(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        model.addAttribute("activeMenu", "community");
        model.addAttribute("postForm", new PostWriteRequest());
        return "post/write";
    }

    @PostMapping("/community/write")
    public String write(@ModelAttribute("postForm") PostWriteRequest form,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        try {
            Long postId = postService.createPost(principal.getName(), form);
            redirectAttributes.addFlashAttribute("writeSuccess", "게시글을 등록했습니다.");
            return "redirect:/community/post/" + postId;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("activeMenu", "community");
            model.addAttribute("errorMessage", ex.getMessage());
            return "post/write";
        } catch (IllegalStateException ex) {
            model.addAttribute("activeMenu", "community");
            model.addAttribute("errorMessage", "게시글을 저장하지 못했습니다. 잠시 후 다시 시도해 주세요.");
            return "post/write";
        }
    }

    @GetMapping({"/community", "/community/list", "/post/list"})
    public String list(Model model) {
        model.addAttribute("activeMenu", "community");
        model.addAttribute("posts", postService.findVisiblePosts());
        return "post/list";
    }

    @GetMapping({"/community/post/{postId}", "/post/view/{postId}"})
    public String detail(@PathVariable Long postId, Principal principal, Model model, HttpSession session) {
        PostDto post = postService.findVisiblePost(postId);
        if (post == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }

        @SuppressWarnings("unchecked")
        Set<Long> viewedPosts = (Set<Long>) session.getAttribute(VIEWED_POSTS_SESSION_KEY);
        if (viewedPosts == null) {
            viewedPosts = Collections.synchronizedSet(new HashSet<Long>());
            session.setAttribute(VIEWED_POSTS_SESSION_KEY, viewedPosts);
        }
        if (viewedPosts.add(postId) && postService.increaseViewCount(postId) > 0) {
            post.setViewCount((post.getViewCount() == null ? 0L : post.getViewCount()) + 1);
        }

        model.addAttribute("activeMenu", "community");
        model.addAttribute("post", post);
        model.addAttribute("comments", postService.findVisibleComments(postId));
        return "post/view";
    }

    @PostMapping("/community/post/{postId}/comment")
    public String comment(@PathVariable Long postId,
            @RequestParam(value = "content", required = false) String content,
            Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";

        try {
            postService.createComment(principal.getName(), postId, content);
            redirectAttributes.addFlashAttribute("commentSuccess", "댓글을 등록했습니다.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("commentError", ex.getMessage());
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("commentError", "댓글을 저장하지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
        return "redirect:/community/post/" + postId;
    }
}
