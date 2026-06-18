package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<StoredUser, String> {

    Optional<StoredUser> findByUsername(String username);
}
