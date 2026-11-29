package com.silo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String facilityName;

    private Double plannedAmount;

    private Double actualAmount;

    private Double variance;

    public Budget() {
    }

    public Budget(String facilityName,
                  Double plannedAmount,
                  Double actualAmount) {

        this.facilityName = facilityName;
        this.plannedAmount = plannedAmount;
        this.actualAmount = actualAmount;
        this.variance = plannedAmount - actualAmount;
    }

    @PrePersist
    @PreUpdate
    public void calculateVariance() {

        if (plannedAmount != null && actualAmount != null) {
            variance = plannedAmount - actualAmount;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public Double getPlannedAmount() {
        return plannedAmount;
    }

    public void setPlannedAmount(Double plannedAmount) {
        this.plannedAmount = plannedAmount;
    }

    public Double getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(Double actualAmount) {
        this.actualAmount = actualAmount;
    }

    public Double getVariance() {
        return variance;
    }

    public void setVariance(Double variance) {
        this.variance = variance;
    }
}