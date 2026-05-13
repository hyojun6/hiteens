package com.graduationproject.hiteens.chat.service;

import com.graduationproject.hiteens.chat.dto.ChatRoomResponse;
import com.graduationproject.hiteens.chat.dto.MessageResponse;
import com.graduationproject.hiteens.chat.entity.ChatRoom;
import com.graduationproject.hiteens.chat.entity.Message;
import com.graduationproject.hiteens.chat.repository.ChatRoomRepository;
import com.graduationproject.hiteens.chat.repository.MessageRepository;
import com.graduationproject.hiteens.concern.dto.ReceiveConcernResponse;
import com.graduationproject.hiteens.concern.entity.Concern;
import com.graduationproject.hiteens.concern.entity.ConcernRegistration;
import com.graduationproject.hiteens.concern.repository.ConcernRegistrationRepository;
import com.graduationproject.hiteens.concern.repository.ConcernRepository;
import com.graduationproject.hiteens.user.entity.Role;
import com.graduationproject.hiteens.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ConcernRegistrationRepository concernRegistrationRepository;
    private final ConcernRepository concernRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public ReceiveConcernResponse receiveConcern(User counselor) {
        ConcernRegistration registration = concernRegistrationRepository.findTopByOrderByCreatedAtAsc()
                .orElseThrow(() -> new NoSuchElementException("등록된 고민이 없습니다."));

        Concern concern = Concern.builder()
                .user(registration.getUser())
                .counselor(counselor)
                .title(registration.getTitle())
                .content(registration.getContent())
                .build();
        concernRepository.save(concern);

        concernRegistrationRepository.delete(registration);

        ChatRoom chatRoom = ChatRoom.builder()
                .concern(concern)
                .user(registration.getUser())
                .counselor(counselor)
                .build();
        chatRoomRepository.save(chatRoom);

        Message firstMessage = Message.builder()
                .chatRoom(chatRoom)
                .sender(registration.getUser())
                .content(registration.getContent())
                .build();
        messageRepository.save(firstMessage);

        return ReceiveConcernResponse.builder()
                .roomId(chatRoom.getRoomId())
                .concernId(concern.getConcernId())
                .title(concern.getTitle())
                .content(concern.getContent())
                .userId(registration.getUser().getUserId())
                .userName(registration.getUser().getName())
                .build();
    }

    @Transactional
    public MessageResponse sendMessage(Long roomId, User sender, String content) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("채팅방을 찾을 수 없습니다."));

        if (!chatRoom.getUser().getUserId().equals(sender.getUserId()) &&
            !chatRoom.getCounselor().getUserId().equals(sender.getUserId())) {
            throw new IllegalArgumentException("해당 채팅방에 참여할 수 없습니다.");
        }

        Message message = Message.builder()
                .chatRoom(chatRoom)
                .sender(sender)
                .content(content)
                .build();
        messageRepository.save(message);

        return MessageResponse.from(message);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long roomId, User user) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("채팅방을 찾을 수 없습니다."));

        if (!chatRoom.getUser().getUserId().equals(user.getUserId()) &&
            !chatRoom.getCounselor().getUserId().equals(user.getUserId())) {
            throw new IllegalArgumentException("해당 채팅방에 접근할 수 없습니다.");
        }

        return messageRepository.findByChatRoom_RoomIdOrderByCreatedAtAsc(roomId)
                .stream()
                .map(MessageResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChatRoomResponse> getChatRooms(User user) {
        List<ChatRoom> rooms;
        if (user.getRole() == Role.COUNSELOR) {
            rooms = chatRoomRepository.findByCounselor_UserId(user.getUserId());
        } else {
            rooms = chatRoomRepository.findByUser_UserId(user.getUserId());
        }
        return rooms.stream()
                .map(ChatRoomResponse::from)
                .collect(Collectors.toList());
    }
}
