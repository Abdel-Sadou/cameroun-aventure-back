package com.camerounaventure.module.booking.repository;

import com.camerounaventure.module.booking.entity.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PromoCodeRepository extends JpaRepository<PromoCode, String> {

    Optional<PromoCode> findByCodeAndDeletedFalse(String code);
}
