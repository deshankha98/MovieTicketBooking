package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredBookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingSeatRepository extends JpaRepository<StoredBookingSeat, String> {

    List<StoredBookingSeat> findByBooking_BookingID(String bookingID);
}
