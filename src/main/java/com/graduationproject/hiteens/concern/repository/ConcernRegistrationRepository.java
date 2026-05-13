package com.graduationproject.hiteens.concern.repository;

import com.graduationproject.hiteens.concern.entity.ConcernRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ConcernRegistrationRepository extends JpaRepository<ConcernRegistration, Long> {
    Optional<ConcernRegistration> findTopByOrderByCreatedAtAsc();
}
