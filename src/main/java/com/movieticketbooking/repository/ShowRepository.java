package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.theater t
            JOIN FETCH t.city c
            WHERE c.id = :cityId
            AND s.startTime >= :startOfDay
            AND s.startTime < :endOfDay
            ORDER BY s.startTime
            """)
    List<Show> findByCityAndDate(@Param("cityId") Long cityId,
                                 @Param("startOfDay") LocalDateTime startOfDay,
                                 @Param("endOfDay") LocalDateTime endOfDay);

    @Query("""
            SELECT s FROM Show s
            JOIN FETCH s.theater t
            WHERE s.startTime >= :from
            AND s.startTime <= :to
            ORDER BY s.startTime
            """)
    List<Show> findShowsStartingBetween(@Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to);
}
