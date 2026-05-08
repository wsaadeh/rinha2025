package com.saadeh.rinha2025.repositories;

import com.saadeh.rinha2025.dto.PaymentsSummaryDTO;
import com.saadeh.rinha2025.entities.Payments;
import com.saadeh.rinha2025.projections.PaymentsSummaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentsRepository extends JpaRepository<Payments, UUID> {
    @Query(nativeQuery = true, value = """
    SELECT     
    CASE pay_service
        WHEN 0 THEN 'DEFAULT'
        WHEN 1 THEN 'FALLBACK'
    END AS pay_service,     
    count(correlation_id) as total_requests,
    cast(sum(amount) as float) as total_amount  
    FROM TB_PAYMENTS group by pay_service
    """)
    List<PaymentsSummaryProjection> summary();
    //cast(sum(amount) as decimal(18,2)) as total_amount
    //CAST(pay_service AS VARCHAR) AS pay_service,

    @Query(nativeQuery = true, value = """
    SELECT     
    CASE pay_service
        WHEN 0 THEN 'DEFAULT'
        WHEN 1 THEN 'FALLBACK'
    END AS pay_service,     
    count(correlation_id) as total_requests,
    cast(sum(amount) as float) as total_amount  
    FROM TB_PAYMENTS 
    WHERE request_at between :from and :to
    GROUP BY pay_service
    """)
    List<PaymentsSummaryProjection> summaryFiltered(Instant from, Instant to);
}
