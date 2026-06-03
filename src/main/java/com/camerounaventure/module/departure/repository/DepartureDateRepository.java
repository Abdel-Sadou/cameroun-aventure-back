package com.camerounaventure.module.departure.repository;

import com.camerounaventure.module.departure.entity.DepartureDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DepartureDateRepository extends JpaRepository<DepartureDate, String> {

    List<DepartureDate> findByCircuitIdAndDeletedFalseOrderByDepartureDateAsc(String circuitId);

    @Query("SELECT d FROM DepartureDate d WHERE d.circuit.id = :circuitId " +
           "AND d.deleted = false AND d.status = 'OPEN' " +
           "AND d.departureDate >= :from AND d.availableSpots > 0 " +
           "ORDER BY d.departureDate ASC")
    List<DepartureDate> findAvailableByCircuitId(
            @Param("circuitId") String circuitId,
            @Param("from") LocalDate from);

    @Query("SELECT COUNT(d) > 0 FROM DepartureDate d WHERE d.guide.id = :guideId " +
           "AND d.departureDate = :date AND d.deleted = false AND d.id <> :excludeId")
    boolean existsByGuideAssignedOnDate(
            @Param("guideId") String guideId,
            @Param("date") LocalDate date,
            @Param("excludeId") String excludeId);

    Optional<DepartureDate> findByIdAndDeletedFalse(String id);
}
