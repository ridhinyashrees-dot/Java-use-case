package com.silo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "telemetry")
public class Telemetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long siloId;

    private Double temperature;

    private Double humidity;

    private String status;

    private LocalDateTime timestamp;

    public Telemetry() {
    }

    public Telemetry(Long siloId,
                     Double temperature,
                     Double humidity,
                     String status,
                     LocalDateTime timestamp) {

        this.siloId = siloId;
        this.temperature = temperature;
        this.humidity = humidity;
        this.status = status;
        this.timestamp = timestamp;
    }

    @PrePersist
    public void setTimestamp() {

        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSiloId() {
        return siloId;
    }

    public void setSiloId(Long siloId) {
        this.siloId = siloId;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}