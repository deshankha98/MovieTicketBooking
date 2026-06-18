package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findBySeatLayoutId(Long seatLayoutId);
}
