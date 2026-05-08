package com.saadeh.rinha2025.dto;

import com.saadeh.rinha2025.entities.PayService;
import com.saadeh.rinha2025.entities.Payments;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentsDTO {
    private UUID correlationId;
    @NotNull(message = "Campo requerido")
    @Positive(message = "O preço deve ser positivo")
    private double amount;
    @Future(message = "Data não pode estar no futuro")
    private Instant requestAt;
    private PayService payService;

    public PaymentsDTO(Payments entity){
        this.correlationId = entity.getCorrelationId();
        this.amount = entity.getAmount();
        this.requestAt = entity.getRequestAt();
        this.payService = entity.getPayService();
    }
}
