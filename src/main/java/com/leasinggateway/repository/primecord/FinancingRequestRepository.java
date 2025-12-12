package com.leasinggateway.repository.primecord;

import com.leasinggateway.model.primecord.FinancingRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FinancingRequestRepository extends JpaRepository<FinancingRequest, Long> {
    Optional<FinancingRequest> getFinancingRequestsById(Long id);

    boolean existsByPrimecordId(String primecordId);
}
