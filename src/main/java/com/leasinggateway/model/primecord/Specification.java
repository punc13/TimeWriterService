package com.leasinggateway.model.primecord;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "specifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Specification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "financing_request_id")
    private FinancingRequest financingRequest;

    @JsonProperty("item_brand")
    @Column(name = "item_brand", nullable = false)
    private String itemBrand;

    @JsonProperty("item_model")
    @Column(name = "item_model", nullable = false)
    private String itemModel;

    @JsonProperty("item_category")
    @Column(name = "item_category", nullable = false)
    private String itemCategory;

    @JsonProperty("item_type_code")
    @Column(name = "item_type_code", nullable = false)
    private String itemTypeCode;

    @JsonProperty("item_manufacture_year")
    @Column(name = "item_manufacture_year", nullable = false)
    private Integer itemManufactureYear;

    @JsonProperty("item_condition")
    @Column(name = "item_condition", nullable = false)
    private Boolean itemCondition; // true - новая, false - бу

    @JsonProperty("item_in_stock")
    @Column(name = "item_in_stock")
    private Boolean itemInStock; // true - в наличии, false - отсутствует

    @JsonProperty("item_price")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "item_price_id")
    private ItemPrice itemPrice;

    @JsonProperty("item_characteristics_id")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "item_characteristics_id")
    private ItemCharacteristics itemCharacteristics;

    @JsonProperty("delivery_id")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;
}
