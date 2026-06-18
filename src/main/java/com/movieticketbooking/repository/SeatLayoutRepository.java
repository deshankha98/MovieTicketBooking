package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredSeatLayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatLayoutRepository extends JpaRepository<StoredSeatLayout, String> {

    Optional<StoredSeatLayout> findByTheater_TheaterID(String theaterID);
}
