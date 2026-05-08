package com.saadeh.rinha2025.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_payments")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Payments {
    @Id
    //@GeneratedValue(strategy = GenerationType.AUTO)
    private UUID correlationId;
    private double amount;
    @Column(columnDefinition = "TIMESTAMP WITHOUT TIME ZONE")
    private Instant requestAt;
    private PayService payService;

}
