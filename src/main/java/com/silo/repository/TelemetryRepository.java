package com.silo.repository;

import com.silo.entity.Telemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelemetryRepository extends JpaRepository<Telemetry, Long> {

    List<Telemetry> findBySiloIdOrderByTimestampDesc(Long siloId);

    List<Telemetry> findTop200ByOrderByTimestampDescIdDesc();

    Optional<Telemetry> findFirstBySiloIdOrderByTimestampDescIdDesc(Long siloId);

    void deleteBySiloId(Long siloId);
}
