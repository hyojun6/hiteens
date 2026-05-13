package com.graduationproject.hiteens.chat.controller;

import com.graduationproject.hiteens.chat.dto.MessageRequest;
import com.graduationproject.hiteens.chat.dto.MessageResponse;
import com.graduationproject.hiteens.chat.service.ChatService;
import com.graduationproject.hiteens.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final ChatService chatService;

    @MessageMapping("/chat.{roomId}")
    @SendTo("/topic/room.{roomId}")
    public MessageResponse sendMessage(
            @DestinationVariable Long roomId,
            @Payload MessageRequest request,
            Principal principal) {
        User user = (User) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
        return chatService.sendMessage(roomId, user, request.getContent());
    }
}
