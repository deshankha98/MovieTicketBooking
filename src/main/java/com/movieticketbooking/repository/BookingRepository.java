package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredBooking;
import com.movieticketbooking.domain.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<StoredBooking, String> {

    @EntityGraph(attributePaths = {"show", "show.theater", "show.theater.city", "bookingSeats", "bookingSeats.showSeat", "bookingSeats.showSeat.seat"})
    List<StoredBooking> findByUser_UserIDOrderByCreatedAtDesc(String userID);

    @EntityGraph(attributePaths = {"user", "show", "show.theater", "show.theater.city", "discountCode"})
    @Query("SELECT b FROM StoredBooking b WHERE b.bookingID = :bookingID")
    Optional<StoredBooking> findDetailedById(@Param("bookingID") String bookingID);

    List<StoredBooking> findByShow_ShowIDAndStatus(String showID, BookingStatus status);
}
