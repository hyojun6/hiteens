package com.graduationproject.hiteens.chat.controller;

import com.graduationproject.hiteens.chat.dto.ChatRoomResponse;
import com.graduationproject.hiteens.chat.dto.MessageResponse;
import com.graduationproject.hiteens.chat.service.ChatService;
import com.graduationproject.hiteens.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/rooms")
    public ResponseEntity<?> getChatRooms(@AuthenticationPrincipal User user) {
        try {
            List<ChatRoomResponse> rooms = chatService.getChatRooms(user);
            return ResponseEntity.ok(rooms);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "채팅방 목록 조회 중 오류가 발생했습니다."));
        }
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable Long roomId,
            @AuthenticationPrincipal User user) {
        try {
            List<MessageResponse> messages = chatService.getMessages(roomId, user);
            return ResponseEntity.ok(messages);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "메시지 조회 중 오류가 발생했습니다."));
        }
    }
}
