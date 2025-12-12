package com.leasinggateway.service.primecord;

import com.leasinggateway.dto.primecord.ScheduleRequestDTO;
import com.leasinggateway.dto.primecord.ScheduleResponseDTO;
import com.leasinggateway.dto.primecord.ScheduleStatusResponseDTO;
import com.leasinggateway.model.primecord.FinancingRequest;
import reactor.core.publisher.Mono;

import java.util.List;

public interface PrimeCordApiService {

    Mono<List<FinancingRequest>> getLeaseRequests();

    Mono<ScheduleResponseDTO> submitSchedule(ScheduleRequestDTO scheduleRequest);

    Mono<ScheduleStatusResponseDTO> getScheduleStatus(String requestId);
}
