package com.hankki.app.member.service;

import com.hankki.app.facility.service.FacilityService;
import com.hankki.app.favorite.service.FacilityFavoriteService;
import com.hankki.app.member.model.MemberApplyPlaceDto;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.model.MemberPointPageDto;
import com.hankki.app.member.model.MemberPointTransactionDto;
import com.hankki.app.member.mapper.MyPageMapper;
import com.hankki.app.member.model.MemberDto;
import com.hankki.app.member.model.MemberJoinRequest;
import com.hankki.app.member.model.MemberUpdateRequest;
import com.hankki.app.member.model.MyPageDto;

import lombok.RequiredArgsConstructor;

@Service					// 업무를 처리하는 클래스라는 표시. Spring이 객체를 만들어 관리한다
@RequiredArgsConstructor	// final 칸을 받는 생성자를 자동으로 만들어 준다
public class MemberService {

	private static final int APPLY_PLACE_LIMIT = 30;	// 업체 신청에서 한 번에 보여 줄 시설 수
	private static final Pattern LOGIN_ID = Pattern.compile("^[a-z0-9_]{1,20}$");		// 영문 소문자, 숫자, 밑줄 20자 이내
	private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	private static final Pattern PHONE = Pattern.compile("^[0-9-]{9,13}$");

	private final MemberMapper memberMapper;				// 회원 SQL을 부른다
	private final BCryptPasswordEncoder passwordEncoder;	// 비밀번호를 암호화한다
	private final MyPageMapper myPageMapper;				// 마이페이지 SQL을 부른다
	private final ProfileImageStorageService profileImageStorageService;	// 프로필 사진을 저장한다
	private final FacilityFavoriteService facilityFavoriteService;	// 회원별 시설 즐겨찾기를 읽는다

	public static String normalizeLoginId(String loginId) {	// 중복 확인, 저장, 로그인이 같은 아이디 기준을 쓰게 한다
		return loginId == null ? "" : loginId.trim().toLowerCase(Locale.ROOT);
	}

	public String checkLoginId(String loginId) {	// 아이디를 쓸 수 없으면 안내 문구를, 쓸 수 있으면 null을 돌려준다
		if (loginId.isEmpty()) return "아이디를 입력해 주세요.";
		if (!LOGIN_ID.matcher(loginId).matches()) return "아이디는 영문 소문자, 숫자, 밑줄(_)로 20자까지 쓸 수 있어요.";
		if (memberMapper.countByLoginId(loginId) > 0) return "이미 쓰는 아이디예요.";
		return null;
	}

	public String checkNickname(String nickname, Long exceptMemberId) {	// 닉네임을 쓸 수 없으면 안내 문구를, 쓸 수 있으면 null을 돌려준다
		if (nickname.isEmpty()) return "닉네임을 입력해 주세요.";
		if (byteLength(nickname) > 50) return "닉네임이 너무 길어요. 한글은 16자까지 쓸 수 있어요.";	// DB 칸이 50바이트
		if (memberMapper.countActiveNickname(nickname, exceptMemberId) > 0) return "이미 쓰는 닉네임이에요.";
		return null;
	}

	public String duplicateMessage(String loginId, String nickname, String email, Long exceptMemberId) {	// UNIQUE 제약에 걸렸을 때 어느 값이 겹쳤는지 다시 찾아 알려 준다
		if (loginId != null && memberMapper.countByLoginId(loginId) > 0) return "이미 쓰는 아이디예요.";
		if (memberMapper.countActiveNickname(nickname, exceptMemberId) > 0) return "이미 쓰는 닉네임이에요.";
		if (memberMapper.countByEmail(email, exceptMemberId) > 0) return "이미 쓰는 이메일이에요.";
		return "이미 쓰는 정보가 있어요. 입력한 값을 확인해 주세요.";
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
		String error = checkProfile(request.getNickname(), request.getMemberName(), request.getEmail(), request.getPhone());
		if (error != null) return error;
		error = checkNickname(request.getNickname(), null);
		if (error != null) return error;

		return checkLoginId(request.getLoginId());
	}

	public String validateUpdate(MemberUpdateRequest request, Long memberId) {	// 입력값이 잘못됐으면 안내 문구를, 괜찮으면 null을 돌려준다
		request.setNickname(trim(request.getNickname()));
		request.setMemberName(trim(request.getMemberName()));
		request.setEmail(trim(request.getEmail()));
		request.setPhone(trim(request.getPhone()));

		if (request.getNickname().isEmpty() || request.getMemberName().isEmpty()
				|| request.getEmail().isEmpty() || request.getPhone().isEmpty()) {
			return "입력하지 않은 항목이 있어요.";
		}
		if (!isEmpty(request.getPassword()) && byteLength(request.getPassword()) > 72) return "비밀번호는 72바이트까지 쓸 수 있어요.";

		String error = checkProfile(request.getNickname(), request.getMemberName(), request.getEmail(), request.getPhone());
		if (error != null) return error;
		return checkNickname(request.getNickname(), memberId);	// 내 닉네임은 빼고 센다
	}

	private String checkProfile(String nickname, String memberName, String email, String phone) {	// 가입과 내 정보가 같은 기준으로 검사한다
		if (byteLength(memberName) > 50) return "이름이 너무 길어요. 한글은 16자까지 쓸 수 있어요.";
		if (byteLength(email) > 254 || !EMAIL.matcher(email).matches()) return "이메일 형식을 확인해 주세요.";
		if (!PHONE.matcher(phone).matches()) return "전화번호 형식을 확인해 주세요.";
		return null;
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

	public int updateProfile(MemberDto member, MemberUpdateRequest request, MultipartFile photo) {	// 내 정보를 저장하고, 저장된 줄 수를 돌려준다

		String oldPath = member.getProfilePath();
		String newPath = profileImageStorageService.store(photo);		// 새 사진이 있으면 저장하고, 없으면 null을 받는다
		String profilePath = newPath != null ? newPath : request.isDeletePhoto() ? null : oldPath;
		request.setProfilePath(profilePath);

		String password = request.getPassword();
		request.setPassword(isEmpty(password) ? null : passwordEncoder.encode(password));	// 비워 두면 비밀번호를 바꾸지 않는다

		int updated;
		try {
			updated = memberMapper.updateMember(member.getMemberId(), request);
		} catch (RuntimeException e) {
			profileImageStorageService.delete(newPath);					// 저장에 실패하면 올린 사진도 지운다
			throw e;
		}

		if (updated == 0) {
			profileImageStorageService.delete(newPath);
		} else if (oldPath != null && !oldPath.equals(profilePath)) {
			profileImageStorageService.delete(oldPath);					// DB에 저장된 뒤에 예전 사진을 지운다
		}
		return updated;
	}

	public int withdraw(Long memberId) {	// 탈퇴 처리하고, 바뀐 줄 수를 돌려준다
		return memberMapper.withdrawMember(memberId);
	}

	public MyPageDto findMyPage(Long memberId) {	// 마이페이지 화면이 읽을 내용을 모은다
		MyPageDto page = new MyPageDto();
		page.setActivity(myPageMapper.findActivitySummary(memberId));
		page.setPointSummary(myPageMapper.findPointSummary(memberId));
		page.setPointTransactions(myPageMapper.findPointTransactions(memberId));
		page.setApplications(myPageMapper.findBusinessApplications(memberId));
		page.setReviews(myPageMapper.findMyReviews(memberId));
		page.setPosts(myPageMapper.findMyPosts(memberId));
		page.setComments(myPageMapper.findMyComments(memberId));
		page.setInquiries(myPageMapper.findMyInquiries(memberId));
		page.setFavorites(facilityFavoriteService.findByMemberId(memberId));
		return page;
	}

	public MemberPointPageDto findPointPage(Long memberId, int months, Long beforeId) {
		if (memberId == null || memberId < 1 || (months != 0 && months != 1 && months != 3) || (beforeId != null && beforeId < 1)) {
			throw new IllegalArgumentException("포인트 조회 조건을 확인해 주세요.");
		}
		java.sql.Date from = months == 0 ? null : java.sql.Date.valueOf(java.time.LocalDate.now().minusMonths(months));
		List<MemberPointTransactionDto> rows = myPageMapper.findPointTransactionPage(memberId, from, beforeId, 31);
		boolean more = rows.size() > 30;
		List<MemberPointTransactionDto> page = more ? rows.subList(0, 30) : rows;
		return new MemberPointPageDto(page, more, more ? page.get(page.size() - 1).getTransactionId() : null);
	}

	public boolean updateReview(Long memberId, Long reviewId, Integer score, String content) {	// 고치지 못했으면 false를 돌려준다 (F-25-03)
		String text = trim(content);
		if (score == null || score < 1 || score > 5) throw new IllegalArgumentException("별점을 1~5점 중에서 골라 주세요.");
		if (text.isEmpty()) throw new IllegalArgumentException("리뷰 내용을 입력해 주세요.");
		if (text.length() > 1000) throw new IllegalArgumentException("리뷰는 1,000자까지 쓸 수 있어요.");

		return myPageMapper.updateMyReview(memberId, reviewId, score, text) == 1;
	}

	public boolean deleteReview(Long memberId, Long reviewId) {	// 지우지 못했으면 false를 돌려준다 (F-25-04)
		return myPageMapper.deleteMyReview(memberId, reviewId) == 1;
	}

	public List<MemberApplyPlaceDto> findApplyPlaces(String kind, String keyword) {	// 업체 신청에서 고를 시설. 전체를 보내면 화면이 멈춰 몇 건만 보낸다
		String facilityType = "park".equals(kind) ? "PARKING" : "RESTAURANT";
		return myPageMapper.findApplyPlaces(facilityType, FacilityService.keywordPatterns(keyword), APPLY_PLACE_LIMIT);
	}

	@Transactional(rollbackFor = Exception.class)
	public boolean applyBusiness(Long memberId, Long facilityId, String proofNote) {	// 업체 신청을 저장한다. 신청할 수 없으면 false를 돌려준다 (F-03-01)
		String proof = trim(proofNote);
		if (facilityId == null) throw new IllegalArgumentException("신청할 시설을 골라 주세요.");
		if (proof.isEmpty()) throw new IllegalArgumentException("증빙 내용을 입력해 주세요.");
		if (byteLength(proof) > 1000) throw new IllegalArgumentException("증빙 내용이 너무 길어요. 한글은 333자까지 쓸 수 있어요.");	// DB 칸이 1,000바이트

		if (myPageMapper.lockApplicant(memberId) == null) return false;
		return myPageMapper.insertBusinessApplication(myPageMapper.nextApplicationId(), memberId, facilityId, proof) == 1;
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
		return value == null ? "" : value.replace("\r\n", "\n").replace('\r', '\n').trim();
	}

	private boolean isEmpty(String value) {
		return value == null || value.isEmpty();
	}

	private int byteLength(String value) {	// DB 칸의 크기는 바이트로 잰다
		return value.getBytes(StandardCharsets.UTF_8).length;
	}

}
