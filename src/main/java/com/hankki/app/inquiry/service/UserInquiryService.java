package com.hankki.app.inquiry.service;

import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;

import com.hankki.app.common.model.PageResult;
import com.hankki.app.inquiry.mapper.UserInquiryMapper;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.UserInquiryDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserInquiryService {	// 이용자 건의게시판 (관리자 답변 처리는 InquiryService가 맡는다)

	private static final String INQUIRY_TYPE = "SERVICE";	// 화면에 종류 선택이 없어 하나로 저장한다. 관리자 화면의 ADMIN_SUGGESTION_TYPE과 같아야 한다

	private final UserInquiryMapper userInquiryMapper;

	private String trim(String value) {
		return value == null ? "" : value.replace("\r\n", "\n").replace('\r', '\n').trim();
	}

	private void checkInquiry(String title, String content) {	// 작성과 수정이 같은 기준으로 검사한다
		if (title.isEmpty()) throw new IllegalArgumentException("제목을 입력해 주세요.");
		if (title.getBytes(StandardCharsets.UTF_8).length > 200) throw new IllegalArgumentException("제목이 너무 길어요. 한글은 66자까지 쓸 수 있어요.");	// DB 칸이 200바이트
		if (content.isEmpty()) throw new IllegalArgumentException("내용을 입력해 주세요.");
		if (content.length() > 5000) throw new IllegalArgumentException("내용은 5,000자까지 쓸 수 있어요.");
	}

	public Long createInquiry(Long memberId, InquiryWriteRequest request) {	// 저장한 건의 번호를 돌려준다
		String title = trim(request.getTitle());
		String content = trim(request.getContent());
		checkInquiry(title, content);

		UserInquiryDto inquiry = new UserInquiryDto();
		inquiry.setInquiryId(userInquiryMapper.nextInquiryId());
		inquiry.setTitle(title);
		inquiry.setContent(content);
		inquiry.setPublicFlag(request.isOpen() ? "Y" : "N");

		if (userInquiryMapper.insertInquiry(inquiry, INQUIRY_TYPE, memberId) != 1) {
			throw new IllegalArgumentException("탈퇴한 계정은 건의를 쓸 수 없어요.");
		}
		return inquiry.getInquiryId();
	}

	public PageResult<UserInquiryDto> findInquiries(int page) {	// 목록 한 쪽을 돌려준다
		PageResult<UserInquiryDto> result = new PageResult<>(page, userInquiryMapper.countInquiries());
		result.setList(userInquiryMapper.findInquiries(result.getStartRow(), result.getEndRow()));
		return result;
	}

	public UserInquiryDto findInquiry(Long inquiryId) {	// 답변까지 함께 읽는다
		UserInquiryDto inquiry = userInquiryMapper.findInquiry(inquiryId);
		if (inquiry != null) inquiry.setOfficialReply(userInquiryMapper.findLatestReply(inquiryId));
		return inquiry;
	}

	public UserInquiryDto findEditableInquiry(Long inquiryId, Long memberId) {	// 지금 고칠 수 있는 본인 건의를 돌려준다. 아니면 null
		return userInquiryMapper.findEditableInquiry(inquiryId, memberId);
	}

	public boolean updateInquiry(Long memberId, Long inquiryId, InquiryWriteRequest request) {	// 고치지 못했으면 false를 돌려준다
		String title = trim(request.getTitle());
		String content = trim(request.getContent());
		checkInquiry(title, content);

		UserInquiryDto inquiry = new UserInquiryDto();
		inquiry.setInquiryId(inquiryId);
		inquiry.setTitle(title);
		inquiry.setContent(content);
		inquiry.setPublicFlag(request.isOpen() ? "Y" : "N");
		return userInquiryMapper.updateInquiry(inquiry, memberId) == 1;
	}

	public boolean deleteInquiry(Long memberId, Long inquiryId) {	// 지우지 못했으면 false를 돌려준다
		return userInquiryMapper.deleteInquiry(inquiryId, memberId) == 1;
	}

}
