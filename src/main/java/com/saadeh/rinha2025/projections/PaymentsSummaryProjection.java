package com.saadeh.rinha2025.projections;

public interface PaymentsSummaryProjection {
    String getPayService();
    Long getTotalRequests();
    Double getTotalAmount();
}
