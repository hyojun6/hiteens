package com.graduationproject.hiteens.chat.repository;

import com.graduationproject.hiteens.chat.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    List<ChatRoom> findByUser_UserId(Long userId);
    List<ChatRoom> findByCounselor_UserId(Long counselorId);
}
