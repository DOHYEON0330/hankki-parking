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
    private String reportNotice;	// 제보로 인정되지 않은 항목의 안내 (보낸 사람에게만 돌려준다)
}
