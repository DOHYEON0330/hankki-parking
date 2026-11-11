package com.hankki.app.inquiry.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.inquiry.model.UserInquiryDto;
import com.hankki.app.inquiry.model.UserSuggestionReplyDto;

@Mapper
public interface UserInquiryMapper {

	Long nextInquiryId();													// 새 건의 번호
	int insertInquiry(@Param("inquiry") UserInquiryDto inquiry, @Param("inquiryType") String inquiryType, @Param("memberId") Long memberId);	// 탈퇴 회원이면 0을 돌려준다
	long countInquiries();													// 건의 수
	List<UserInquiryDto> findInquiries(@Param("startRow") int startRow, @Param("endRow") int endRow);	// 건의 목록의 한 쪽 (비공개 건의는 화면에서 가린다)
	UserInquiryDto findInquiry(@Param("inquiryId") Long inquiryId);			// 건의 하나 (볼 수 있는지는 컨트롤러가 판단한다)
	UserSuggestionReplyDto findLatestReply(@Param("inquiryId") Long inquiryId);	// 최신 관리자 답변
	UserInquiryDto findEditableInquiry(@Param("inquiryId") Long inquiryId, @Param("memberId") Long memberId);	// 지금 고칠 수 있는 본인 건의 (아니면 null)
	int updateInquiry(@Param("inquiry") UserInquiryDto inquiry, @Param("memberId") Long memberId);	// 본인 건의가 아니거나 탈퇴 회원이면 0을 돌려준다
	int deleteInquiry(@Param("inquiryId") Long inquiryId, @Param("memberId") Long memberId);		// 본인 건의가 아니거나 탈퇴 회원이면 0을 돌려준다

}
