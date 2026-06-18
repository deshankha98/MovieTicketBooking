package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.PricingTier;
import com.movieticketbooking.domain.enums.SeatTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PricingTierRepository extends JpaRepository<PricingTier, Long> {

    List<PricingTier> findByTheaterId(Long theaterId);

    Optional<PricingTier> findByTheaterIdAndTier(Long theaterId, SeatTier tier);
}
