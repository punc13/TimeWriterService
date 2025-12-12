package com.leasinggateway.service.primecord.impl;

import com.leasinggateway.model.primecord.FinancingRequest;
import com.leasinggateway.repository.primecord.FinancingRequestRepository;
import com.leasinggateway.service.primecord.FinancingRequestService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancingRequestServiceImpl implements FinancingRequestService {

    private final FinancingRequestRepository repository;

    @Override
    public FinancingRequest getFinancingRequestById(Long id) {
        return repository.getFinancingRequestsById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("FinancingRequest c id %s не найден!", id)));
    }

    @Override
    public void saveEntity(FinancingRequest financingRequest) {
        if (financingRequest != null) {
            repository.save(financingRequest);
        }
        throw new IllegalArgumentException("FinancingRequest не может быть null");
    }

    @Override
    public List<FinancingRequest> getAllFinancingRequests() {
        return repository.findAll();
    }
}
