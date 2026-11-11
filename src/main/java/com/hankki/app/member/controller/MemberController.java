package com.hankki.app.member.controller;

import java.util.List;
import com.hankki.app.member.model.MemberApplyPlaceDto;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MemberUpdateRequest;
import com.hankki.app.member.model.MyPageDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

	private static final long ROLE_ADMIN = 4L;	// 서비스 관리자 역할 번호
	private static final String ACTIVITY_REVIEW = "/member/mypage?tab=activity&act=review";	// 내 활동의 리뷰 목록 주소

	private final MemberService memberService;	// 회원가입을 처리한다

	@GetMapping("/join")
	public String join(@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long loginMemberId) {
		return loginMemberId != null ? "redirect:/map" : "member/join";	// 로그인한 회원은 새 계정을 만들지 않는다 (F-02-01)
	}
	@PostMapping("/join")									// POST /member/join 요청이 오면 아래 메서드를 실행한다
	public String join(MemberJoinRequest request,			// 폼에서 보낸 값을 상자에 담아 받는다
						@RequestParam(required = false) MultipartFile photo,	// 프로필 사진 (선택)
						@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long loginMemberId,	// 화면을 거치지 않은 요청도 막는다
						Model model) {
		if (loginMemberId != null) return "redirect:/map";
		String error = memberService.validateJoin(request);	// 화면을 거치지 않은 요청도 서버에서 다시 확인한다
		if (error != null) {
			model.addAttribute("joinError", error);
			return "member/join";
		}
		try {
			memberService.join(request, photo);				// 사진과 암호화한 비밀번호를 저장한다
		} catch (DuplicateKeyException e) {					// 아이디, 닉네임, 이메일이 겹쳐 UNIQUE 제약에 걸린 경우
			model.addAttribute("joinError", memberService.duplicateMessage(request.getLoginId(), request.getNickname(), request.getEmail(), null));
			return "member/join";
		} catch (IllegalArgumentException | IllegalStateException e) {	// 사진 형식이나 크기가 맞지 않거나 저장하지 못한 경우
			model.addAttribute("joinError", e.getMessage());
			return "member/join";
		}
		return "redirect:/auth/login?joined=1";				// 로그인 화면으로 보내고 가입 완료 안내를 띄운다
	}
	@GetMapping("/check-id")								// 아이디 중복 확인 버튼이 부르는 주소
	@ResponseBody											// 화면 대신 값을 JSON으로 돌려준다
	public Map<String, Object> checkId(@RequestParam(defaultValue = "") String loginId) {
		String id = MemberService.normalizeLoginId(loginId);
		String error = memberService.checkLoginId(id);

		Map<String, Object> result = new HashMap<>();
		result.put("loginId", id);							// 공백 제거와 소문자 변환을 거친 아이디
		result.put("available", error == null);
		result.put("message", error == null ? "쓸 수 있는 아이디예요." : error);
		return result;
	}
	@GetMapping("/check-nickname")							// 닉네임 칸에서 벗어날 때 화면이 부르는 주소
	@ResponseBody
	public Map<String, Object> checkNickname(@RequestParam(defaultValue = "") String nickname,
			@SessionAttribute(name = AuthDto.SESSION_MEMBER_ID, required = false) Long memberId) {	// 로그인한 회원은 내 닉네임을 빼고 센다
		String error = memberService.checkNickname(nickname.trim(), memberId);

		Map<String, Object> result = new HashMap<>();
		result.put("available", error == null);
		result.put("message", error == null ? "쓸 수 있는 닉네임이에요." : error);
		return result;
	}
	@GetMapping("/mypage/data")								// 마이페이지 화면이 부르는 주소
	@ResponseBody
	public ResponseEntity<MyPageDto> mypageData(HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);	// 요청 값이 아니라 세션의 회원 번호로만 읽는다
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return ResponseEntity.ok(memberService.findMyPage(memberId));
	}
	@GetMapping("/mypage/points")
	@ResponseBody
	public ResponseEntity<?> pointPage(@RequestParam(defaultValue = "1") int months,
			@RequestParam(required = false) Long before, HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		try {
			return ResponseEntity.ok(memberService.findPointPage(memberId, months, before));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
		}
	}

	@GetMapping("/apply-places")							// 업체 신청에서 고를 시설을 찾는다
	@ResponseBody
	public ResponseEntity<List<MemberApplyPlaceDto>> applyPlaces(@RequestParam(defaultValue = "food") String kind,
			@RequestParam(required = false) String keyword, HttpSession session) {
		if (session.getAttribute(AuthDto.SESSION_MEMBER_ID) == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return ResponseEntity.ok(memberService.findApplyPlaces(kind, keyword));
	}
	@GetMapping("/mypage")		// GET /member/mypage 요청이 오면 아래 메서드를 실행한다
	public String mypage(@RequestParam(required = false) String tab, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {	// 로그인 전이면 로그인 뒤 돌아올 주소를 함께 넘긴다
			redirect.addAttribute("back", tab == null ? "/member/mypage" : "/member/mypage?tab=" + tab);
			return "redirect:/auth/login";
		}

		MemberDto member = memberService.findById(memberId);	// 화면에 보여 줄 회원 정보를 읽는다
		if (!isActive(member)) return leftMember(session, redirect);
		if ("admin".equals(AuthDto.from(member).getRole())) return "redirect:/admin/dashboard";	// 운영자는 마이페이지를 쓰지 않는다

		model.addAttribute("member", member);
		return "member/mypage";	// 보여줄 화면 이름을 돌려준다
	}
	@PostMapping("/mypage/info")							// 내 정보 저장 (F-02-04)
	public String updateInfo(MemberUpdateRequest request,	// 폼에서 보낸 값 중 바꿀 수 있는 값만 받는다
							@RequestParam(required = false) MultipartFile photo,	// 새 프로필 사진 (선택)
							HttpSession session,
							RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);	// 요청 값이 아니라 세션의 회원 번호로만 저장한다
		if (memberId == null) {
			redirect.addAttribute("back", "/member/mypage");
			return "redirect:/auth/login";
		}
		MemberDto member = memberService.findById(memberId);
		if (!isActive(member)) return leftMember(session, redirect);

		String error = memberService.validateUpdate(request, memberId);	// 화면을 거치지 않은 요청도 서버에서 다시 확인한다
		if (error != null) {
			redirect.addFlashAttribute("infoError", error);
			return "redirect:/member/mypage?tab=info";
		}
		try {
			if (memberService.updateProfile(member, request, photo) == 0) return leftMember(session, redirect);
			redirect.addFlashAttribute("flash", "내 정보를 저장했어요.");
		} catch (DuplicateKeyException e) {						// 닉네임이나 이메일이 겹쳐 UNIQUE 제약에 걸린 경우
			redirect.addFlashAttribute("infoError", memberService.duplicateMessage(null, request.getNickname(), request.getEmail(), memberId));
		} catch (IllegalArgumentException | IllegalStateException e) {	// 사진 형식이나 크기가 맞지 않거나 저장하지 못한 경우
			redirect.addFlashAttribute("infoError", e.getMessage());
		}
		return "redirect:/member/mypage?tab=info";				// 다시 읽은 값으로 화면을 보여 준다
	}
	@PostMapping("/mypage/apply")							// 업체 신청 (F-03-01)
	public String apply(@RequestParam(required = false) Long facilityId, @RequestParam(defaultValue = "") String proofNote,
						HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {
			redirect.addAttribute("back", "/member/mypage?tab=apply");
			return "redirect:/auth/login";
		}

		try {
			boolean saved = memberService.applyBusiness(memberId, facilityId, proofNote);
			redirect.addFlashAttribute("flash", saved ? "업체 신청을 보냈어요. 처리 결과는 이 화면에서 볼 수 있어요." : "신청할 수 없어요. 아래 신청 규칙을 확인해 주세요.");
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:/member/mypage?tab=apply";
	}
	@PostMapping("/mypage/review/edit")						// 내 리뷰 수정 (F-25-03)
	public String editReview(@RequestParam Long reviewId, @RequestParam(required = false) Integer score, @RequestParam(defaultValue = "") String content,
							HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {
			redirect.addAttribute("back", ACTIVITY_REVIEW);
			return "redirect:/auth/login";
		}

		try {
			boolean saved = memberService.updateReview(memberId, reviewId, score, content);
			redirect.addFlashAttribute("flash", saved ? "리뷰를 수정했어요." : "수정할 수 없는 리뷰예요.");
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("flash", e.getMessage());
		}
		return "redirect:" + ACTIVITY_REVIEW;
	}
	@PostMapping("/mypage/review/delete")					// 내 리뷰 삭제 (F-25-04)
	public String deleteReview(@RequestParam Long reviewId, HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {
			redirect.addAttribute("back", ACTIVITY_REVIEW);
			return "redirect:/auth/login";
		}

		boolean deleted = memberService.deleteReview(memberId, reviewId);
		redirect.addFlashAttribute("flash", deleted ? "리뷰를 삭제했어요." : "삭제할 수 없는 리뷰예요.");
		return "redirect:" + ACTIVITY_REVIEW;
	}
	@PostMapping("/withdraw")								// 회원탈퇴 (F-02-05)
	public String withdraw(HttpSession session, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {
			redirect.addAttribute("back", "/member/mypage?tab=withdraw");
			return "redirect:/auth/login";
		}
		MemberDto member = memberService.findById(memberId);
		if (!isActive(member)) return leftMember(session, redirect);

		if (member.getRoleId() != null && member.getRoleId() == ROLE_ADMIN) {	// 서비스 관리자는 회원가입으로 다시 만들 수 없다
			redirect.addFlashAttribute("flash", "서비스 관리자 계정은 탈퇴할 수 없어요.");
			return "redirect:/member/mypage?tab=withdraw";
		}

		memberService.withdraw(memberId);
		session.invalidate();									// 이 브라우저의 로그인을 끝낸다
		redirect.addFlashAttribute("flash", "회원탈퇴가 처리됐어요.");
		return "redirect:/map";
	}

	private boolean isActive(MemberDto member) {	// 지금도 쓸 수 있는 계정인지
		return member != null && !"Y".equals(member.getWithdrawnFlag());
	}

	private String leftMember(HttpSession session, RedirectAttributes redirect) {	// 탈퇴한 회원의 세션은 끝내고 안내와 함께 로그인 화면으로 보낸다
		session.invalidate();
		redirect.addAttribute("error", "left");
		return "redirect:/auth/login";
	}
}
