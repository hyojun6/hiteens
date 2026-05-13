package com.graduationproject.hiteens.email.service;

import com.graduationproject.hiteens.user.entity.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final StringRedisTemplate redisTemplate;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final List<String> COUNSELOR_EMAIL_DOMAINS = Arrays.asList("hs.kr", "ac.kr");
    private static final int CODE_TTL_MINUTES = 10;
    private static final int VERIFIED_TTL_MINUTES = 30;
    private static final String CODE_KEY_PREFIX = "email:code:";
    private static final String VERIFIED_KEY_PREFIX = "email:verified:";

    public void sendVerificationEmail(String email, Role role) {
        if (role == Role.COUNSELOR) {
            validateCounselorEmailDomain(email);
        }

        String code = getOrCreateCode(email);
        sendEmail(email, code);
    }

    public void resendVerificationEmail(String email, Role role) {
        if (role == Role.COUNSELOR) {
            validateCounselorEmailDomain(email);
        }

        String codeKey = CODE_KEY_PREFIX + email;
        String existingCode = redisTemplate.opsForValue().get(codeKey);

        if (existingCode != null) {
            sendEmail(email, existingCode);
        } else {
            String newCode = generateVerificationCode();
            redisTemplate.opsForValue().set(codeKey, newCode, CODE_TTL_MINUTES, TimeUnit.MINUTES);
            sendEmail(email, newCode);
        }
    }

    public boolean verifyEmail(String email, String code) {
        String codeKey = CODE_KEY_PREFIX + email;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (storedCode != null && storedCode.equals(code)) {
            // 코드는 TTL(10분) 만료로 자연 삭제되도록 유지 — signup에서 재검증이 필요하기 때문
            redisTemplate.opsForValue().set(
                    VERIFIED_KEY_PREFIX + email, "true", VERIFIED_TTL_MINUTES, TimeUnit.MINUTES);
            return true;
        }
        return false;
    }

    public boolean isEmailVerified(String email) {
        return "true".equals(redisTemplate.opsForValue().get(VERIFIED_KEY_PREFIX + email));
    }

    private String getOrCreateCode(String email) {
        String codeKey = CODE_KEY_PREFIX + email;
        String existing = redisTemplate.opsForValue().get(codeKey);
        if (existing != null) {
            return existing;
        }
        String newCode = generateVerificationCode();
        redisTemplate.opsForValue().set(codeKey, newCode, CODE_TTL_MINUTES, TimeUnit.MINUTES);
        return newCode;
    }

    private void validateCounselorEmailDomain(String email) {
        String domain = email.substring(email.lastIndexOf("@") + 1);
        boolean isValidDomain = COUNSELOR_EMAIL_DOMAINS.stream().anyMatch(domain::endsWith);
        if (!isValidDomain) {
            throw new IllegalArgumentException("상담사는 hs.kr 또는 ac.kr 도메인 이메일만 사용할 수 있습니다.");
        }
    }

    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    private void sendEmail(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Hi-Teens 이메일 인증 코드");
        message.setText(String.format(
                "안녕하세요, Hi-Teens입니다.\n\n" +
                "회원가입을 위한 인증 코드는 다음과 같습니다:\n\n" +
                "%s\n\n" +
                "이 코드는 %d분 동안 유효합니다.\n\n" +
                "본인이 요청하지 않은 경우 이 메일을 무시하세요.",
                code, CODE_TTL_MINUTES
        ));
        mailSender.send(message);
    }
}
