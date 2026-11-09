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
    private String senderRole;	// MEMBER · OWNER(이 방 시설의 업체 담당자) · ADMIN(서비스 관리자). 서버가 DB로 정한다
    private String reportNotice;	// 제보로 인정되지 않은 항목의 안내 (보낸 사람에게만 돌려준다)
}
