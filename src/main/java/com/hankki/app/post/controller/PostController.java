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
import com.hankki.app.common.model.PageResult;
import com.hankki.app.post.model.PostWriteRequest;
import com.hankki.app.post.model.UserPostDto;
import com.hankki.app.post.service.UserPostService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/post")
@RequiredArgsConstructor
public class PostController {

	private static final String VIEWED_POSTS = "viewedPosts";	// 같은 세션에서 조회 수를 한 번만 올리기 위한 세션 키
	private static final String FROM_MYPAGE = "mypage";			// 내 활동에서 보낸 요청이라는 표시
	private static final String ACTIVITY_COMMENT = "redirect:/member/mypage?tab=activity&act=comment";	// 내 활동의 댓글 목록으로 돌아간다

	private final UserPostService userPostService;

	@GetMapping("/list")
	public String list(@RequestParam(defaultValue = "question") String type, @RequestParam(defaultValue = "1") int page, Model model) {
		String board = "share".equals(type) ? "share" : "question";
		PageResult<UserPostDto> result = userPostService.findVisiblePosts(board, page);
		model.addAttribute("type", board);
		model.addAttribute("list", result.getList());
		model.addAttribute("pager", result);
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
			if (viewed.add(postId) && userPostService.increaseViewCount(postId) == 1) {
				post.setViewCount((post.getViewCount() == null ? 0L : post.getViewCount()) + 1L);
			}
			model.addAttribute("comments", userPostService.findComments(postId));	// 볼 수 있는 글의 댓글만 읽는다 (F-27-05)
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

	@GetMapping("/edit")
	public String editForm(@RequestParam Long postId, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/edit?postId=", redirect);

		UserPostDto post = userPostService.findEditablePost(postId, memberId);	// 작성자 본인인지 서버에서 확인한다 (F-27-03)
		if (post == null) return backToList("수정할 수 없는 글이에요.", redirect);

		model.addAttribute("dto", post);
		return "post/write";
	}

	@PostMapping("/edit")
	public String edit(@RequestParam Long postId, PostWriteRequest request, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/edit?postId=", redirect);

		UserPostDto post = userPostService.findEditablePost(postId, memberId);
		if (post == null) return backToList("수정할 수 없는 글이에요.", redirect);

		try {
			if (!userPostService.updatePost(memberId, postId, request)) return backToList("수정할 수 없는 글이에요.", redirect);
		} catch (IllegalArgumentException e) {
			post.setTitle(request.getTitle());		// 입력한 값을 그대로 보여 주고 안내한다
			post.setContent(request.getContent());
			model.addAttribute("dto", post);
			model.addAttribute("errorMessage", e.getMessage());
			return "post/write";
		}
		redirect.addAttribute("postId", postId);
		redirect.addFlashAttribute("flash", "글을 수정했어요.");
		return "redirect:/post/view";
	}

	@PostMapping("/delete")
	public String delete(@RequestParam Long postId, @RequestParam(defaultValue = "question") String type, @RequestParam(defaultValue = "") String back,
							HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/view?postId=", redirect);

		boolean deleted = userPostService.deletePost(memberId, postId);
		if (FROM_MYPAGE.equals(back)) {	// 내 활동에서 지웠으면 내 활동으로 돌아간다
			redirect.addFlashAttribute("flash", deleted ? "글을 삭제했어요." : "삭제할 수 없는 글이에요.");
			return "redirect:/member/mypage?tab=activity&act=post";
		}
		if (!deleted) return backToList("삭제할 수 없는 글이에요.", redirect);

		redirect.addAttribute("type", "share".equals(type) ? "share" : "question");
		redirect.addFlashAttribute("flash", "글을 삭제했어요.");
		return "redirect:/post/list";
	}

	@PostMapping("/comment/write")
	public String writeComment(@RequestParam Long postId, @RequestParam(required = false) Long parentCommentId, @RequestParam(defaultValue = "") String content,
								HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/view?postId=", redirect);

		try {
			boolean saved = userPostService.createComment(memberId, postId, parentCommentId, content);
			redirect.addFlashAttribute("flash", saved ? "댓글을 등록했어요." : "댓글을 쓸 수 없어요. 글이 지워졌거나 쓸 수 없는 계정이에요.");
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return backToComments(postId, redirect);
	}

	@PostMapping("/comment/edit")
	public String editComment(@RequestParam Long postId, @RequestParam Long commentId, @RequestParam(defaultValue = "") String content, @RequestParam(defaultValue = "") String back,
								HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/view?postId=", redirect);

		try {
			boolean saved = userPostService.updateComment(memberId, postId, commentId, content);
			redirect.addFlashAttribute("flash", saved ? "댓글을 수정했어요." : "수정할 수 없는 댓글이에요.");
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return FROM_MYPAGE.equals(back) ? ACTIVITY_COMMENT : backToComments(postId, redirect);
	}

	@PostMapping("/comment/delete")
	public String deleteComment(@RequestParam Long postId, @RequestParam Long commentId, @RequestParam(defaultValue = "") String back,
								HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return loginFirst(postId, "/post/view?postId=", redirect);

		boolean deleted = userPostService.deleteComment(memberId, postId, commentId);
		redirect.addFlashAttribute("flash", deleted ? "댓글을 삭제했어요." : "삭제할 수 없는 댓글이에요.");
		return FROM_MYPAGE.equals(back) ? ACTIVITY_COMMENT : backToComments(postId, redirect);
	}

	private String loginFirst(Long postId, String backPath, RedirectAttributes redirect) {	// 로그인한 뒤 돌아올 주소를 함께 넘긴다
		redirect.addAttribute("back", backPath + postId);
		return "redirect:/auth/login";
	}

	private String backToList(String message, RedirectAttributes redirect) {
		redirect.addFlashAttribute("flash", message);
		return "redirect:/post/list";
	}

	private String backToComments(Long postId, RedirectAttributes redirect) {
		redirect.addAttribute("postId", postId);
		return "redirect:/post/view#comments";
	}

}
