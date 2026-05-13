package com.graduationproject.hiteens.concern.repository;

import com.graduationproject.hiteens.concern.entity.Concern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConcernRepository extends JpaRepository<Concern, Long> {
}
