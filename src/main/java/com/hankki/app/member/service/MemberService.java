package com.hankki.app.member.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MyPageDto;

import lombok.RequiredArgsConstructor;

@Service					// 업무를 처리하는 클래스라는 표시. Spring이 객체를 만들어 관리한다
@RequiredArgsConstructor	// final 칸을 받는 생성자를 자동으로 만들어 준다
public class MemberService {

	private static final Pattern LOGIN_ID = Pattern.compile("^[a-z0-9_]{1,20}$");		// 영문 소문자, 숫자, 밑줄 20자 이내
	private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	private static final Pattern PHONE = Pattern.compile("^[0-9-]{9,13}$");

	private final MemberMapper memberMapper;				// 회원 SQL을 부른다
	private final BCryptPasswordEncoder passwordEncoder;	// 비밀번호를 암호화한다
	private final MyPageMapper myPageMapper;				// 마이페이지 SQL을 부른다
	private final ProfileImageStorageService profileImageStorageService;	// 프로필 사진을 저장한다

	public static String normalizeLoginId(String loginId) {	// 중복 확인, 저장, 로그인이 같은 아이디 기준을 쓰게 한다
		return loginId == null ? "" : loginId.trim().toLowerCase(Locale.ROOT);
	}

	public String checkLoginId(String loginId) {	// 아이디를 쓸 수 없으면 안내 문구를, 쓸 수 있으면 null을 돌려준다
		if (loginId.isEmpty()) return "아이디를 입력해 주세요.";
		if (!LOGIN_ID.matcher(loginId).matches()) return "아이디는 영문 소문자, 숫자, 밑줄(_)로 20자까지 쓸 수 있어요.";
		if (memberMapper.countByLoginId(loginId) > 0) return "이미 쓰는 아이디예요.";
		return null;
	}

	public String validateJoin(MemberJoinRequest request) {	// 입력값이 잘못됐으면 안내 문구를, 괜찮으면 null을 돌려준다
		request.setLoginId(normalizeLoginId(request.getLoginId()));
		request.setNickname(trim(request.getNickname()));
		request.setMemberName(trim(request.getMemberName()));
		request.setEmail(trim(request.getEmail()));
		request.setPhone(trim(request.getPhone()));

		if (isEmpty(request.getPassword()) || request.getNickname().isEmpty() || request.getMemberName().isEmpty()
				|| request.getEmail().isEmpty() || request.getPhone().isEmpty()) {
			return "입력하지 않은 항목이 있어요.";
		}
		if (byteLength(request.getPassword()) > 72) return "비밀번호는 72바이트까지 쓸 수 있어요.";	// BCrypt가 처리하는 최대 길이
		if (byteLength(request.getNickname()) > 50) return "닉네임이 너무 길어요. 한글은 16자까지 쓸 수 있어요.";	// DB 칸이 50바이트
		if (byteLength(request.getMemberName()) > 50) return "이름이 너무 길어요. 한글은 16자까지 쓸 수 있어요.";
		if (byteLength(request.getEmail()) > 254 || !EMAIL.matcher(request.getEmail()).matches()) return "이메일 형식을 확인해 주세요.";
		if (!PHONE.matcher(request.getPhone()).matches()) return "전화번호 형식을 확인해 주세요.";

		return checkLoginId(request.getLoginId());
	}

	public int join(MemberJoinRequest request, MultipartFile photo) {	// 회원가입을 처리하고, 저장된 줄 수를 돌려준다

		String profilePath = profileImageStorageService.store(photo);	// 사진이 있으면 저장하고, 없으면 null을 받는다
		request.setProfilePath(profilePath);

		String hash = passwordEncoder.encode(request.getPassword());	// 비밀번호를 BCrypt 값으로 바꾼다
		request.setPassword(hash);										// 상자의 비밀번호를 암호화한 값으로 교체한다

		try {
			return memberMapper.insertMember(request);					// DB에 저장하고 결과를 돌려준다
		} catch (RuntimeException e) {
			profileImageStorageService.delete(profilePath);				// 저장에 실패하면 올린 사진도 지운다
			throw e;
		}
	}

	public MyPageDto findMyPage(Long memberId) {	// 마이페이지 화면이 읽을 내용을 모은다
		MyPageDto page = new MyPageDto();
		page.setActivity(myPageMapper.findActivitySummary(memberId));
		page.setPointSummary(myPageMapper.findPointSummary(memberId));
		page.setPointTransactions(myPageMapper.findPointTransactions(memberId));
		page.setApplications(myPageMapper.findBusinessApplications(memberId));
		return page;
	}

	public MemberDto authenticate(String loginId, String password) {	// 아이디와 비밀번호가 맞으면 회원을, 틀리면 null을 돌려준다
		if (isEmpty(password)) return null;
		MemberDto member = memberMapper.selectByLoginId(normalizeLoginId(loginId));
		if (member == null || !passwordEncoder.matches(password, member.getPasswordHash())) return null;
		return member;
	}

	public MemberDto findById(Long memberId) {	// 회원 번호로 현재 회원 정보를 찾는다
		return memberMapper.selectById(memberId);
	}

	private String trim(String value) {
		return value == null ? "" : value.trim();
	}

	private boolean isEmpty(String value) {
		return value == null || value.isEmpty();
	}

	private int byteLength(String value) {	// DB 칸의 크기는 바이트로 잰다
		return value.getBytes(StandardCharsets.UTF_8).length;
	}

}
