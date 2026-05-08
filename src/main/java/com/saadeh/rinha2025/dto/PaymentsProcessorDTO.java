package com.saadeh.rinha2025.dto;

import com.saadeh.rinha2025.entities.Payments;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentsProcessorDTO {
    private UUID correlationId;
    private double amount;
    private Instant requestAt;


    public PaymentsProcessorDTO(Payments entity){
        this.correlationId = entity.getCorrelationId();
        this.amount = entity.getAmount();
        this.requestAt = entity.getRequestAt();

    }
}
