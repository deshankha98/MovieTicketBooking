package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredPricingTier;
import com.movieticketbooking.domain.enums.SeatTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PricingTierRepository extends JpaRepository<StoredPricingTier, String> {

    List<StoredPricingTier> findByTheater_TheaterID(String theaterID);

    Optional<StoredPricingTier> findByTheater_TheaterIDAndTier(String theaterID, SeatTier tier);
}
