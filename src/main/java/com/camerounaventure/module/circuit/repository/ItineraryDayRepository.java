package com.camerounaventure.module.circuit.repository;

import com.camerounaventure.module.circuit.entity.ItineraryDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItineraryDayRepository extends JpaRepository<ItineraryDay, String> {
    List<ItineraryDay> findAllByCircuitIdOrderByDayNumberAsc(String circuitId);

    @Modifying
    @Query("DELETE FROM ItineraryDay d WHERE d.circuit.id = :circuitId")
    void deleteAllByCircuitId(@Param("circuitId") String circuitId);
}
