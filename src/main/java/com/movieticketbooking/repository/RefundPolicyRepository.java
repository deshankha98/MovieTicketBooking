package com.movieticketbooking.repository;

import com.movieticketbooking.domain.entity.StoredExpiryByTimeRefundPolicy;
import com.movieticketbooking.domain.entity.StoredRefundPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RefundPolicyRepository extends JpaRepository<StoredRefundPolicy, String> {

    @Query("""
            SELECT p FROM StoredExpiryByTimeRefundPolicy p
            WHERE p.active = true
            ORDER BY p.minHoursBeforeShow DESC
            """)
    List<StoredExpiryByTimeRefundPolicy> findActiveExpiryByTimePoliciesOrderByMinHoursBeforeShowDesc();
}
