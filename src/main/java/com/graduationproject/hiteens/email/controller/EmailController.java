package com.graduationproject.hiteens.email.controller;

import com.graduationproject.hiteens.email.dto.SendVerificationEmailRequest;
import com.graduationproject.hiteens.email.dto.VerifyEmailRequest;
import com.graduationproject.hiteens.email.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/send-verification")
    public ResponseEntity<?> sendVerificationEmail(@Valid @RequestBody SendVerificationEmailRequest request) {
        try {
            emailService.sendVerificationEmail(request.getEmail(), request.getRole());
            return ResponseEntity.ok(Map.of("message", "인증 코드가 이메일로 전송되었습니다."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "이메일 전송 중 오류가 발생했습니다."));
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerificationEmail(@Valid @RequestBody SendVerificationEmailRequest request) {
        try {
            emailService.resendVerificationEmail(request.getEmail(), request.getRole());
            return ResponseEntity.ok(Map.of("message", "인증 코드가 재전송되었습니다."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "이메일 재전송 중 오류가 발생했습니다."));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        boolean isVerified = emailService.verifyEmail(request.getEmail(), request.getVerificationCode());

        if (isVerified) {
            return ResponseEntity.ok(Map.of("message", "이메일 인증이 완료되었습니다."));
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "유효하지 않거나 만료된 인증 코드입니다."));
        }
    }
}
