package com.silo.service;

import com.silo.entity.SiloUnit;
import com.silo.entity.Telemetry;
import com.silo.exception.ResourceNotFoundException;
import com.silo.repository.SiloUnitRepository;
import com.silo.repository.TelemetryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SiloService {

    private final SiloUnitRepository siloUnitRepository;
    private final TelemetryRepository telemetryRepository;

    public static final double HUMIDITY_THRESHOLD = 65.0;

    public SiloService(SiloUnitRepository siloUnitRepository,
                       TelemetryRepository telemetryRepository) {

        this.siloUnitRepository = siloUnitRepository;
        this.telemetryRepository = telemetryRepository;
    }

    // ---------------- SILOS ----------------

    public SiloUnit addSilo(SiloUnit siloUnit) {
        validateSilo(siloUnit);
        siloUnit.setId(null);
        return siloUnitRepository.save(siloUnit);
    }

    public List<SiloUnit> getAllSilos() {
        return siloUnitRepository.findAll();
    }

    public SiloUnit getSiloById(Long id) {

        return siloUnitRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Silo not found with ID: " + id));
    }

    public SiloUnit updateSilo(Long id, SiloUnit siloUnit) {

        SiloUnit existingSilo = getSiloById(id);
        validateSilo(siloUnit);

        existingSilo.setSiloName(siloUnit.getSiloName());
        existingSilo.setLocation(siloUnit.getLocation());
        existingSilo.setCapacity(siloUnit.getCapacity());
        existingSilo.setStatus(siloUnit.getStatus());

        return siloUnitRepository.save(existingSilo);
    }

    @Transactional
    public void deleteSilo(Long id) {

        if (!siloUnitRepository.existsById(id)) {
            throw new ResourceNotFoundException("Silo not found with ID: " + id);
        }

        // remove the readings that belong to this silo as well
        telemetryRepository.deleteBySiloId(id);
        siloUnitRepository.deleteById(id);
    }

    private void validateSilo(SiloUnit silo) {

        if (silo.getSiloName() == null || silo.getSiloName().isBlank()) {
            throw new IllegalArgumentException("Silo name is required.");
        }
        if (silo.getLocation() == null || silo.getLocation().isBlank()) {
            throw new IllegalArgumentException("Location is required.");
        }
        if (silo.getCapacity() == null || silo.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        if (silo.getStatus() == null || silo.getStatus().isBlank()) {
            silo.setStatus("ACTIVE");
        }
        silo.setStatus(silo.getStatus().trim().toUpperCase());
    }

    // ---------------- TELEMETRY ----------------

    public Telemetry addTelemetry(Telemetry telemetry) {

        if (telemetry.getSiloId() == null || !siloUnitRepository.existsById(telemetry.getSiloId())) {
            throw new IllegalArgumentException("Please choose a valid silo.");
        }
        if (telemetry.getTemperature() == null) {
            throw new IllegalArgumentException("Temperature is required.");
        }
        if (telemetry.getHumidity() == null
                || telemetry.getHumidity() < 0 || telemetry.getHumidity() > 100) {
            throw new IllegalArgumentException("Humidity must be between 0 and 100.");
        }

        telemetry.setId(null);
        telemetry.setStatus(checkAeration(telemetry.getHumidity()));

        return telemetryRepository.save(telemetry);
    }

    public List<Telemetry> getTelemetry(Long siloId) {

        return telemetryRepository
                .findBySiloIdOrderByTimestampDesc(siloId);
    }

    public List<Telemetry> getRecentTelemetry() {
        return telemetryRepository.findTop200ByOrderByTimestampDescIdDesc();
    }

    public List<Telemetry> getLatestTelemetryPerSilo() {

        List<Telemetry> latest = new ArrayList<>();

        for (SiloUnit silo : siloUnitRepository.findAll()) {
            telemetryRepository
                    .findFirstBySiloIdOrderByTimestampDescIdDesc(silo.getId())
                    .ifPresent(latest::add);
        }
        return latest;
    }

    public void deleteTelemetry(Long id) {

        if (!telemetryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Telemetry reading not found with ID: " + id);
        }
        telemetryRepository.deleteById(id);
    }

    // ---------------- AERATION ----------------

    public String checkAeration(Double humidity) {

        if (humidity != null && humidity > HUMIDITY_THRESHOLD) {
            return "AERATION REQUIRED";
        }

        return "NORMAL";
    }
}
