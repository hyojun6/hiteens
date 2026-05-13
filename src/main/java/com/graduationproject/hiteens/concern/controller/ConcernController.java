package com.graduationproject.hiteens.concern.controller;

import com.graduationproject.hiteens.chat.service.ChatService;
import com.graduationproject.hiteens.concern.dto.ConcernCreateRequest;
import com.graduationproject.hiteens.concern.dto.ConcernResponse;
import com.graduationproject.hiteens.concern.dto.ReceiveConcernResponse;
import com.graduationproject.hiteens.concern.service.ConcernService;
import com.graduationproject.hiteens.user.entity.Role;
import com.graduationproject.hiteens.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/concerns")
@RequiredArgsConstructor
public class ConcernController {

    private final ConcernService concernService;
    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<?> createConcern(
            @Valid @RequestBody ConcernCreateRequest request,
            @AuthenticationPrincipal User user) {
        if (user.getRole() != Role.USER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "USER 역할만 고민을 작성할 수 있습니다."));
        }
        try {
            ConcernResponse response = concernService.createConcern(request, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "고민 등록 중 오류가 발생했습니다."));
        }
    }

    @PostMapping("/receive")
    public ResponseEntity<?> receiveConcern(@AuthenticationPrincipal User user) {
        if (user.getRole() != Role.COUNSELOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "COUNSELOR 역할만 고민을 받을 수 있습니다."));
        }
        try {
            ReceiveConcernResponse response = chatService.receiveConcern(user);
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "고민을 받는 중 오류가 발생했습니다."));
        }
    }
}
