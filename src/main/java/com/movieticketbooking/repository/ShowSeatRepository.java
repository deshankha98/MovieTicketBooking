package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("""
            SELECT ss FROM ShowSeat ss
            JOIN FETCH ss.seat s
            WHERE ss.show.id = :showId
            ORDER BY s.rowLabel, s.seatNumber
            """)
    List<ShowSeat> findByShowIdWithSeat(@Param("showId") Long showId);

    List<ShowSeat> findByShowIdAndIdIn(Long showId, List<Long> ids);

    @Query("""
            SELECT ss FROM ShowSeat ss
            JOIN FETCH ss.seat
            WHERE ss.id IN :ids
            """)
    List<ShowSeat> findAllByIdWithSeat(@Param("ids") List<Long> ids);

    Optional<ShowSeat> findByShowIdAndSeatId(Long showId, Long seatId);

    List<ShowSeat> findByStatusAndHoldExpiresAtBefore(ShowSeatStatus status, LocalDateTime now);
}
