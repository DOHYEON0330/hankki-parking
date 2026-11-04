package com.hankki.app.post.controller;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.model.UserPostDto;
import com.hankki.app.post.service.UserPostService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/post")
@RequiredArgsConstructor
public class PostController {

	private static final String VIEWED_POSTS = "viewedPosts";	// 같은 세션에서 조회 수를 한 번만 올리기 위한 세션 키

	private final UserPostService userPostService;

	@GetMapping("/list")
	public String list(@RequestParam(defaultValue = "question") String type, Model model) {
		String board = "share".equals(type) ? "share" : "question";
		model.addAttribute("type", board);
		model.addAttribute("list", userPostService.findVisiblePosts(board));
		return "post/list";
	}

	@GetMapping("/view")
	public String view(@RequestParam Long postId, HttpSession session, Model model) {
		UserPostDto post = userPostService.findVisiblePost(postId);
		if (post != null) {
			@SuppressWarnings("unchecked")
			Set<Long> viewed = (Set<Long>) session.getAttribute(VIEWED_POSTS);
			if (viewed == null) {
				viewed = Collections.synchronizedSet(new HashSet<Long>());
				session.setAttribute(VIEWED_POSTS, viewed);
			}
			if (viewed.add(postId)) userPostService.increaseViewCount(postId);
		}
		model.addAttribute("dto", post);	// 없거나 숨긴 글이면 화면이 안내를 보여 준다
		return "post/view";
	}

	@GetMapping("/write")
	public String writeForm(@RequestParam(defaultValue = "question") String type, HttpSession session, Model model, RedirectAttributes redirect) {
		String board = "share".equals(type) ? "share" : "question";
		if (session.getAttribute(AuthDto.SESSION_MEMBER_ID) == null) {
			redirect.addAttribute("back", "/post/write?type=" + board);
			return "redirect:/auth/login";
		}
		model.addAttribute("type", board);
		return "post/write";
	}

	@PostMapping("/write")
	public String write(PostWriteRequest request, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		String board = "share".equals(request.getType()) ? "share" : "question";
		if (memberId == null) {
			redirect.addAttribute("back", "/post/write?type=" + board);
			return "redirect:/auth/login";
		}
		try {
			Long postId = userPostService.createPost(memberId, request);
			redirect.addAttribute("postId", postId);
			redirect.addFlashAttribute("flash", "글을 등록했어요.");
			return "redirect:/post/view";
		} catch (IllegalArgumentException e) {
			model.addAttribute("type", board);
			model.addAttribute("errorMessage", e.getMessage());
			return "post/write";
		}
	}

}
