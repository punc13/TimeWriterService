package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleStatusResponseDTO {
    private String requestId;
    private Integer status; // 1 – выбран, 2 – не выбран, 0 – получен
    private String statusDatetime;
    private ScheduleDTO schedule;
    private ContactDataDTO data;
    private ScheduleDocumentsDTO documents;
    private Integer result;
    private String resultDescription;
}
