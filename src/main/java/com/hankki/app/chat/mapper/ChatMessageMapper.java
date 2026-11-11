package com.hankki.app.chat.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatReportSummaryDto;

@Mapper
public interface ChatMessageMapper {
    List<ChatMessageDto> findRecentMessages(@Param("roomId") Long roomId);
    List<ChatMessageDto> findEarlierMessages(@Param("roomId") Long roomId, @Param("beforeId") Long beforeId);
    ChatReportSummaryDto findRecentReportSummary(@Param("roomId") Long roomId);
    Long lockMemberForReport(@Param("memberId") Long memberId);
    int hasRecentApprovedReport(@Param("memberId") Long memberId, @Param("facilityId") Long facilityId, @Param("reportItemId") Long reportItemId);
    Long findExistingMessageId(@Param("memberId") Long memberId, @Param("requestKey") String requestKey);
    Long findReportItemId(@Param("itemCode") String itemCode);
    Long nextMemberReportId();
    ChatMessageDto findMessageById(@Param("messageId") Long messageId);
    int insertMessage(ChatMessageDto message);
    int insertMemberReport(@Param("reportId") Long reportId,
                           @Param("facilityId") Long facilityId,
                           @Param("messageId") Long messageId,
                           @Param("reportItemId") Long reportItemId,
                           @Param("textValue") String textValue,
                           @Param("unitName") String unitName,
                           @Param("checkStatus") String checkStatus,
                           @Param("checkReason") String checkReason,
                           @Param("gpsStatus") String gpsStatus,
                           @Param("memberId") Long memberId);
}
