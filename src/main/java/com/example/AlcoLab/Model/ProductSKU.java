package com.example.AlcoLab.Model;

import com.example.AlcoLab.Model.enums.AlcoholCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "product_skus")
@Getter
@Setter
@NoArgsConstructor
public class ProductSKU extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private LiquorStore store;

    @Column(nullable = false)
    private String brandName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,columnDefinition = "VARCHAR(50)")
    private AlcoholCategory category;

    @Column(nullable = false)
    private int volumeMl;         // e.g., 750, 500, 330

    @Column(nullable = false)
    private double abvPercentage; // e.g., 42.8

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    boolean available;

    @Version
    private int version;
}
