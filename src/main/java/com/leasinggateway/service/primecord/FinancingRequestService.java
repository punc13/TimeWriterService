package com.leasinggateway.service.primecord;

import com.leasinggateway.model.primecord.FinancingRequest;

import java.util.List;

public interface FinancingRequestService {

    FinancingRequest getFinancingRequestById(Long id);

    void saveEntity(FinancingRequest financingRequest);

    List<FinancingRequest> getAllFinancingRequests();
}
