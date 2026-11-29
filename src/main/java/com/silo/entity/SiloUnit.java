package com.silo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "silo_units")
public class SiloUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String siloName;

    private String location;

    private Double capacity;

    private String status;

    public SiloUnit() {
    }

    public SiloUnit(String siloName, String location,
                    Double capacity, String status) {

        this.siloName = siloName;
        this.location = location;
        this.capacity = capacity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSiloName() {
        return siloName;
    }

    public void setSiloName(String siloName) {
        this.siloName = siloName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getCapacity() {
        return capacity;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}