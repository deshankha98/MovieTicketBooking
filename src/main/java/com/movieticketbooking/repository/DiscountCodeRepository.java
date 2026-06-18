package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredDiscountCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiscountCodeRepository extends JpaRepository<StoredDiscountCode, String> {

    Optional<StoredDiscountCode> findByCodeIgnoreCase(String code);
}
