package com.silo.controller;

import com.silo.entity.SiloUnit;
import com.silo.entity.Telemetry;
import com.silo.service.SiloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/silos")
@CrossOrigin
public class SiloController {

    private final SiloService siloService;

    public SiloController(SiloService siloService) {
        this.siloService = siloService;
    }

    // ---------------- SILO UNITS ----------------

    @PostMapping("/units")
    public ResponseEntity<SiloUnit> addSilo(@RequestBody SiloUnit siloUnit) {
        return ResponseEntity.ok(siloService.addSilo(siloUnit));
    }

    @GetMapping("/units")
    public ResponseEntity<List<SiloUnit>> getAllSilos() {
        return ResponseEntity.ok(siloService.getAllSilos());
    }

    @GetMapping("/units/{id}")
    public ResponseEntity<SiloUnit> getSiloById(@PathVariable Long id) {
        return ResponseEntity.ok(siloService.getSiloById(id));
    }

    @PutMapping("/units/{id}")
    public ResponseEntity<SiloUnit> updateSilo(@PathVariable Long id,
                                               @RequestBody SiloUnit siloUnit) {
        return ResponseEntity.ok(siloService.updateSilo(id, siloUnit));
    }

    @DeleteMapping("/units/{id}")
    public ResponseEntity<Map<String, String>> deleteSilo(@PathVariable Long id) {
        siloService.deleteSilo(id);
        return ResponseEntity.ok(Map.of("message", "Silo deleted successfully"));
    }

    // ---------------- TELEMETRY ----------------

    @PostMapping("/telemetry")
    public ResponseEntity<Telemetry> addTelemetry(@RequestBody Telemetry telemetry) {
        return ResponseEntity.ok(siloService.addTelemetry(telemetry));
    }

    // recent readings for all silos
    @GetMapping("/telemetry")
    public ResponseEntity<List<Telemetry>> getRecentTelemetry() {
        return ResponseEntity.ok(siloService.getRecentTelemetry());
    }

    // newest reading of every silo
    @GetMapping("/telemetry/latest")
    public ResponseEntity<List<Telemetry>> getLatestTelemetry() {
        return ResponseEntity.ok(siloService.getLatestTelemetryPerSilo());
    }

    @GetMapping("/telemetry/{siloId}")
    public ResponseEntity<List<Telemetry>> getTelemetry(@PathVariable Long siloId) {
        return ResponseEntity.ok(siloService.getTelemetry(siloId));
    }

    @DeleteMapping("/telemetry/{id}")
    public ResponseEntity<Map<String, String>> deleteTelemetry(@PathVariable Long id) {
        siloService.deleteTelemetry(id);
        return ResponseEntity.ok(Map.of("message", "Reading deleted successfully"));
    }

    // ---------------- AERATION ----------------

    @GetMapping("/aeration/check")
    public ResponseEntity<String> checkAeration(@RequestParam Double humidity) {
        return ResponseEntity.ok(siloService.checkAeration(humidity));
    }
}
