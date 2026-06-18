package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<StoredSeat, String> {

    List<StoredSeat> findBySeatLayout_SeatLayoutID(String seatLayoutID);

    boolean existsBySeatLayout_SeatLayoutIDAndRowLabelAndSeatNumberAndSeatIDNot(String seatLayoutID, String rowLabel,
                                                                                int seatNumber, String seatID);
}
