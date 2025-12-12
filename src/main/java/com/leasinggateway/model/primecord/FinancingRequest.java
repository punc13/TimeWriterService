package com.leasinggateway.model.primecord;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "financing_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class FinancingRequest {

    @Id
    @JsonInclude
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonProperty("id")
    @Column(name = "primecord_id", unique = true, nullable = false)
    private String primecordId;

    @OneToMany(mappedBy = "financingRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Specification> specifications = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "requirement_id")
    private Requirement requirement;

    @JsonProperty("appeal_code")
    @Column(name = "appeal_code", nullable = false)
    private String appealCode;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "lessee_id")
    private Lessee lessee;
}
