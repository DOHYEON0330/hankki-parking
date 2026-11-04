package com.hankki.app.member.controller;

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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.auth.model.AuthDto;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MyPageDto;
import com.hankki.app.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

	private final MemberService memberService;	// 회원가입을 처리한다

	@GetMapping("/join")
	public String join() {
		return "member/join";
	}
	@PostMapping("/join")									// POST /member/join 요청이 오면 아래 메서드를 실행한다
	public String join(MemberJoinRequest request,			// 폼에서 보낸 값을 상자에 담아 받는다
						@RequestParam(required = false) MultipartFile photo,	// 프로필 사진 (선택)
						Model model) {
		String error = memberService.validateJoin(request);	// 화면을 거치지 않은 요청도 서버에서 다시 확인한다
		if (error != null) {
			model.addAttribute("joinError", error);
			return "member/join";
		}
		try {
			memberService.join(request, photo);				// 사진과 암호화한 비밀번호를 저장한다
		} catch (DuplicateKeyException e) {					// 같은 아이디로 동시에 가입해 UNIQUE 제약에 걸린 경우
			model.addAttribute("joinError", "이미 쓰는 아이디예요.");
			return "member/join";
		} catch (IllegalArgumentException e) {				// 사진 형식이나 크기가 맞지 않는 경우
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
	@GetMapping("/mypage/data")								// 마이페이지 화면이 부르는 주소
	@ResponseBody
	public ResponseEntity<MyPageDto> mypageData(HttpSession session) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);	// 요청 값이 아니라 세션의 회원 번호로만 읽는다
		if (memberId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		return ResponseEntity.ok(memberService.findMyPage(memberId));
	}
	@GetMapping("/mypage")		// GET /member/mypage 요청이 오면 아래 메서드를 실행한다
	public String mypage(@RequestParam(required = false) String tab, HttpSession session, Model model, RedirectAttributes redirect) {
		Long memberId = (Long) session.getAttribute(AuthDto.SESSION_MEMBER_ID);
		if (memberId == null) {	// 로그인 전이면 로그인 뒤 돌아올 주소를 함께 넘긴다
			redirect.addAttribute("back", tab == null ? "/member/mypage" : "/member/mypage?tab=" + tab);
			return "redirect:/auth/login";
		}

		MemberDto member = memberService.findById(memberId);	// 세션 값만 믿지 않고 현재 상태를 다시 읽는다
		if (member == null || "Y".equals(member.getWithdrawnFlag())) {
			session.invalidate();
			redirect.addAttribute("error", "left");
			return "redirect:/auth/login";
		}

		session.setAttribute(AuthDto.SESSION_AUTH, AuthDto.from(member));
		model.addAttribute("member", member);
		return "member/mypage";	// 보여줄 화면 이름을 돌려준다
	}
}
