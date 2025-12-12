package com.leasinggateway.dto.primecord;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ScheduleDocumentsDTO {
    @JsonProperty("link_st_lc_document_package")
    private String linkStLcDocumentPackage;
}
