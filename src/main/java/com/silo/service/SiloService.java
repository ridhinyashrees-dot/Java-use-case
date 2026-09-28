package com.silo.service;

import com.silo.entity.SiloUnit;
import com.silo.entity.Telemetry;
import com.silo.repository.SiloUnitRepository;
import com.silo.repository.TelemetryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SiloService {

    private final SiloUnitRepository siloUnitRepository;
    private final TelemetryRepository telemetryRepository;

    private static final double HUMIDITY_THRESHOLD = 65.0;

    public SiloService(SiloUnitRepository siloUnitRepository,
                       TelemetryRepository telemetryRepository) {

        this.siloUnitRepository = siloUnitRepository;
        this.telemetryRepository = telemetryRepository;
    }

    public SiloUnit addSilo(SiloUnit siloUnit) {
        return siloUnitRepository.save(siloUnit);
    }

    public List<SiloUnit> getAllSilos() {
        return siloUnitRepository.findAll();
    }

    public SiloUnit getSiloById(Long id) {

        return siloUnitRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Silo not found with ID: " + id));
    }

    public Telemetry addTelemetry(Telemetry telemetry) {

        if (telemetry.getHumidity() != null &&
                telemetry.getHumidity() > HUMIDITY_THRESHOLD) {

            telemetry.setStatus("AERATION REQUIRED");

        } else {

            telemetry.setStatus("NORMAL");
        }

        return telemetryRepository.save(telemetry);
    }

    public List<Telemetry> getTelemetry(Long siloId) {

        return telemetryRepository
                .findBySiloIdOrderByTimestampDesc(siloId);
    }

    public String checkAeration(Double humidity) {

        if (humidity != null && humidity > HUMIDITY_THRESHOLD) {

            return "AERATION REQUIRED";

        }

        return "NORMAL";
    }
    // Edit a silo
    public SiloUnit updateSilo(Long id, SiloUnit siloUnit) {

    SiloUnit existingSilo = siloUnitRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Silo not found with ID: " + id));

    existingSilo.setSiloName(siloUnit.getSiloName());
    existingSilo.setLocation(siloUnit.getLocation());
    existingSilo.setCapacity(siloUnit.getCapacity());
    existingSilo.setStatus(siloUnit.getStatus());

    return siloUnitRepository.save(existingSilo);
}

// Delete a silo
public void deleteSilo(Long id) {

    if (!siloUnitRepository.existsById(id)) {
        throw new RuntimeException("Silo not found with ID: " + id);
    }

    siloUnitRepository.deleteById(id);
}
}