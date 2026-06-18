package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<StoredPayment, String> {

    Optional<StoredPayment> findByBooking_BookingID(String bookingID);
}
