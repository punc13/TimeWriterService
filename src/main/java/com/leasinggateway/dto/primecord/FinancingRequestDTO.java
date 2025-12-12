package com.leasinggateway.dto.primecord;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.leasinggateway.model.primecord.*;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancingRequestDTO {

    @JsonProperty("id")
    private String primecordId;

    private List<Specification> specifications;
    private Vendor vendor;

    @JsonProperty("appeal_code")
    private String appealCode;
    private Lessee lessee;
    private Requirement requirement;

    // Конвертер в сущность
    public FinancingRequest toEntity() {
        FinancingRequest entity = new FinancingRequest();
        entity.setPrimecordId(this.primecordId);
        entity.setSpecifications(this.specifications);
        entity.setVendor(this.vendor);
        entity.setAppealCode(this.appealCode);
        entity.setLessee(this.lessee);
        entity.setRequirement(this.requirement);
        return entity;
    }
}
