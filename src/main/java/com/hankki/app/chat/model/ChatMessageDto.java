package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageDto {
    private Long messageId;
    private Long roomId;
    private Long memberId;
    private String nickname;
    private String messageType;
    private String content;
    private String requestKey;
    private String sentTime;
    private String gpsStatus;
    private String ownerFlag;	// 보낸 회원이 이 시설의 업체 담당자면 Y
    private String reportNotice;	// 제보로 인정되지 않은 항목의 안내 (보낸 사람에게만 돌려준다)
}
