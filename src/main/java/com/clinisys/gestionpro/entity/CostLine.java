package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cost_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CostLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Category of cost (e.g. "Licences", "Matériel", "Main d'œuvre")
    @Column(name = "cost_type")
    private String costType;

    // Vendor or person name
    @Column(name = "vendor_labor_name")
    private String vendorLaborName;

    // Unit rate (hourly, daily, flat fee)
    // BigDecimal is used for financial values to avoid floating point errors
    @Column(precision = 10, scale = 2)
    private BigDecimal rate;

    // Quantity (hours, days, units)
    private Integer qty;

    // amount = rate * qty
    // Stored in DB for reporting purposes
    // Also validated server-side on save
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    // Many cost lines belong to one charter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "charter_id", nullable = false)
    private ProjectCharter charter;

    // Convenience method — recalculates amount from rate and qty
    // Called by the service before saving to ensure consistency
    public void recalculate() {
        if (rate != null && qty != null) {
            this.amount = rate.multiply(BigDecimal.valueOf(qty));
        } else {
            this.amount = BigDecimal.ZERO;
        }
    }
}