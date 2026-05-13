package com.graduationproject.hiteens.chat.dto;

import com.graduationproject.hiteens.chat.entity.ChatRoom;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoomResponse {

    private Long roomId;
    private Long concernId;
    private String concernTitle;
    private Long userId;
    private String userName;
    private Long counselorId;
    private String counselorName;
    private LocalDateTime createdAt;

    public static ChatRoomResponse from(ChatRoom chatRoom) {
        return ChatRoomResponse.builder()
                .roomId(chatRoom.getRoomId())
                .concernId(chatRoom.getConcern().getConcernId())
                .concernTitle(chatRoom.getConcern().getTitle())
                .userId(chatRoom.getUser().getUserId())
                .userName(chatRoom.getUser().getName())
                .counselorId(chatRoom.getCounselor().getUserId())
                .counselorName(chatRoom.getCounselor().getName())
                .createdAt(chatRoom.getCreatedAt())
                .build();
    }
}
