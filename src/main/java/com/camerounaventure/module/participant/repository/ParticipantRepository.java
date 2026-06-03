package com.camerounaventure.module.participant.repository;

import com.camerounaventure.module.participant.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParticipantRepository extends JpaRepository<Participant, String> {

    List<Participant> findAllByBookingId(String bookingId);

    @Modifying
    @Query("DELETE FROM Participant p WHERE p.booking.id = :bookingId")
    void deleteAllByBookingId(@Param("bookingId") String bookingId);
}
