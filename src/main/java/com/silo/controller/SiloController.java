package com.silo.controller;

import com.silo.entity.SiloUnit;
import com.silo.entity.Telemetry;
import com.silo.service.SiloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/silos")
@CrossOrigin
public class SiloController {

    private final SiloService siloService;

    public SiloController(SiloService siloService) {
        this.siloService = siloService;
    }

    // Add a silo unit
    @PostMapping("/units")
    public ResponseEntity<SiloUnit> addSilo(
            @RequestBody SiloUnit siloUnit) {

        return ResponseEntity.ok(
                siloService.addSilo(siloUnit)
        );
    }

    // Get all silo units
    @GetMapping("/units")
    public ResponseEntity<List<SiloUnit>> getAllSilos() {

        return ResponseEntity.ok(
                siloService.getAllSilos()
        );
    }

    // Get silo by ID
    @GetMapping("/units/{id}")
    public ResponseEntity<SiloUnit> getSiloById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                siloService.getSiloById(id)
        );
    }

    // Add telemetry
    @PostMapping("/telemetry")
    public ResponseEntity<Telemetry> addTelemetry(
            @RequestBody Telemetry telemetry) {

        return ResponseEntity.ok(
                siloService.addTelemetry(telemetry)
        );
    }

    // Get telemetry for a silo
    @GetMapping("/telemetry/{siloId}")
    public ResponseEntity<List<Telemetry>> getTelemetry(
            @PathVariable Long siloId) {

        return ResponseEntity.ok(
                siloService.getTelemetry(siloId)
        );
    }

    // Check aeration requirement
    @GetMapping("/aeration/check")
    public ResponseEntity<String> checkAeration(
            @RequestParam Double humidity) {

        return ResponseEntity.ok(
                siloService.checkAeration(humidity)
        );
    }
    // Edit silo
@PutMapping("/units/{id}")
public ResponseEntity<SiloUnit> updateSilo(
        @PathVariable Long id,
        @RequestBody SiloUnit siloUnit) {

    return ResponseEntity.ok(
            siloService.updateSilo(id, siloUnit)
    );
}

// Delete silo
@DeleteMapping("/units/{id}")
public ResponseEntity<String> deleteSilo(
        @PathVariable Long id) {

    siloService.deleteSilo(id);

    return ResponseEntity.ok(
            "Silo deleted successfully"
    );
}
}