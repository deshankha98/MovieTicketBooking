package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredShow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<StoredShow, String> {

    @Query("""
            SELECT s FROM StoredShow s
            JOIN FETCH s.theater t
            JOIN FETCH t.city c
            WHERE c.cityID = :cityID
            AND s.startTime >= :startOfDay
            AND s.startTime < :endOfDay
            ORDER BY s.startTime
            """)
    List<StoredShow> findByCityAndDate(@Param("cityID") String cityID,
                                       @Param("startOfDay") LocalDateTime startOfDay,
                                       @Param("endOfDay") LocalDateTime endOfDay);

    @Query("""
            SELECT s FROM StoredShow s
            JOIN FETCH s.theater t
            WHERE s.startTime >= :from
            AND s.startTime <= :to
            ORDER BY s.startTime
            """)
    List<StoredShow> findShowsStartingBetween(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to);
}
