package com.hankki.app.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRoomDto {
    private Long roomId;
    private Long facilityId;
    private String roomName;
    private String placeType;
    private String facilityName;
    private Double latitude;
    private Double longitude;
}
