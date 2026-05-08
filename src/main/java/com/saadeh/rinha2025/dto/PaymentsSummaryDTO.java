package com.saadeh.rinha2025.dto;

import com.saadeh.rinha2025.entities.PayService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentsSummaryDTO {
    //private PayService payService;
    private Double totalAmount;
    private Long totalRequests;
}
