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
}
