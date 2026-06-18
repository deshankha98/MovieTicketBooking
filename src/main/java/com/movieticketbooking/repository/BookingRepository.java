package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"show", "show.theater", "show.theater.city", "bookingSeats", "bookingSeats.showSeat", "bookingSeats.showSeat.seat"})
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"show", "show.theater", "bookingSeats", "bookingSeats.showSeat", "bookingSeats.showSeat.seat", "user"})
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findDetailedById(@Param("id") Long id);
}
