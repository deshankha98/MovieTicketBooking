package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredShowSeat;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository extends JpaRepository<StoredShowSeat, String> {

    @Query("""
            SELECT ss FROM StoredShowSeat ss
            JOIN FETCH ss.seat s
            WHERE ss.show.showID = :showID
            ORDER BY s.rowLabel, s.seatNumber
            """)
    List<StoredShowSeat> findByShowIdWithSeat(@Param("showID") String showID);

    @Query("""
            SELECT ss FROM StoredShowSeat ss
            JOIN FETCH ss.seat
            WHERE ss.show.showID = :showID AND ss.showSeatID IN :showSeatIDs
            """)
    List<StoredShowSeat> findByShowIdAndIdInWithSeat(@Param("showID") String showID,
                                                     @Param("showSeatIDs") List<String> showSeatIDs);

    @Query("""
            SELECT ss FROM StoredShowSeat ss
            JOIN FETCH ss.seat
            WHERE ss.showSeatID IN :showSeatIDs
            """)
    List<StoredShowSeat> findAllByIdWithSeat(@Param("showSeatIDs") List<String> showSeatIDs);

    Optional<StoredShowSeat> findByShow_ShowIDAndSeat_SeatID(String showID, String seatID);

    List<StoredShowSeat> findByStatusAndHoldExpiresAtBefore(ShowSeatStatus status, LocalDateTime now);
}
