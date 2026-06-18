package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredCity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CityRepository extends JpaRepository<StoredCity, String> {

    Optional<StoredCity> findByNameIgnoreCase(String name);
}
