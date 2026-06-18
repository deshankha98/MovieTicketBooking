package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.SeatLayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatLayoutRepository extends JpaRepository<SeatLayout, Long> {

    List<SeatLayout> findByTheaterId(Long theaterId);
}
