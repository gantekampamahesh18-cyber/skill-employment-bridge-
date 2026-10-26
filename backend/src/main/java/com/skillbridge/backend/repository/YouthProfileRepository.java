package com.skillbridge.backend.repository;

import com.skillbridge.backend.model.YouthProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YouthProfileRepository
        extends JpaRepository<YouthProfile, Long> {
}
