package com.hankki.app.inquiry.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hankki.app.inquiry.mapper.InquiryMapper;
import com.hankki.app.inquiry.model.InquiryDto;
import com.hankki.app.inquiry.model.InquiryWriteRequest;
import com.hankki.app.inquiry.model.SuggestionReplyDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InquiryService {
    private final InquiryMapper inquiryMapper;

    public Long createInquiry(String loginId, InquiryWriteRequest request) {
        if (loginId == null || loginId.trim().isEmpty()) {
            throw new IllegalArgumentException("로그인 후 건의를 작성할 수 있습니다.");
        }
        String type = request.getInquiryType() == null ? "" : request.getInquiryType().trim();
        if (!"SERVICE".equals(type) && !"INFO".equals(type)
                && !"ERROR".equals(type) && !"OTHER".equals(type)) {
            throw new IllegalArgumentException("건의 유형을 선택해 주세요.");
        }
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        String content = request.getContent() == null ? "" : request.getContent().trim();
        String publicFlag = request.getPublicFlag();
        if (title.isEmpty() || title.length() > 200) {
            throw new IllegalArgumentException("제목은 1자 이상 200자 이하로 입력해 주세요.");
        }
        if (content.isEmpty() || content.length() > 4000) {
            throw new IllegalArgumentException("내용은 1자 이상 4,000자 이하로 입력해 주세요.");
        }
        if (!"Y".equals(publicFlag) && !"N".equals(publicFlag)) {
            throw new IllegalArgumentException("공개 여부를 선택해 주세요.");
        }

        InquiryDto inquiry = new InquiryDto();
        inquiry.setInquiryId(inquiryMapper.nextInquiryId());
        inquiry.setInquiryType(type);
        inquiry.setTitle(title);
        inquiry.setContent(content);
        inquiry.setPublicFlag(publicFlag);
        if (inquiryMapper.insertInquiry(inquiry, loginId) != 1) {
            throw new IllegalStateException("회원 정보를 확인할 수 없어 건의를 저장하지 못했습니다.");
        }
        return inquiry.getInquiryId();
    }

    public List<InquiryDto> findVisibleInquiries(String loginId) {
        return inquiryMapper.findVisibleInquiries(loginId);
    }

    public InquiryDto findVisibleInquiry(Long inquiryId, String loginId) {
        InquiryDto inquiry = inquiryMapper.findVisibleInquiry(inquiryId, loginId);
        if (inquiry != null) {
            SuggestionReplyDto reply = inquiryMapper.findLatestReply(inquiryId);
            inquiry.setOfficialReply(reply);
        }
        return inquiry;
    }
}
