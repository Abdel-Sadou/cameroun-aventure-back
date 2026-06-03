package com.camerounaventure.module.destination.repository;

import com.camerounaventure.module.destination.entity.Destination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, String> {
    Optional<Destination> findBySlug(String slug);
    Page<Destination> findAllByPublishedTrueAndDeletedFalse(Pageable pageable);
    Optional<Destination> findByIdAndDeletedFalse(String id);
}
