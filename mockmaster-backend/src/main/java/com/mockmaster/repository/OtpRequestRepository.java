package com.mockmaster.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.mockmaster.model.OtpRequest;

public interface OtpRequestRepository extends JpaRepository<OtpRequest, Long> {
    Optional<OtpRequest> findFirstByIdentifierAndUsedFalseOrderByCreatedAtDesc(String identifier);
}
