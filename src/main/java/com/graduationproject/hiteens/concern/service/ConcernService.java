package com.graduationproject.hiteens.concern.service;

import com.graduationproject.hiteens.concern.dto.ConcernCreateRequest;
import com.graduationproject.hiteens.concern.dto.ConcernResponse;
import com.graduationproject.hiteens.concern.entity.ConcernRegistration;
import com.graduationproject.hiteens.concern.repository.ConcernRegistrationRepository;
import com.graduationproject.hiteens.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConcernService {

    private final ConcernRegistrationRepository concernRegistrationRepository;

    @Transactional
    public ConcernResponse createConcern(ConcernCreateRequest request, User user) {
        ConcernRegistration registration = ConcernRegistration.builder()
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        ConcernRegistration saved = concernRegistrationRepository.save(registration);
        return ConcernResponse.from(saved);
    }
}
