package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredTheater;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheaterRepository extends JpaRepository<StoredTheater, String> {

    List<StoredTheater> findByCity_CityID(String cityID);
}
