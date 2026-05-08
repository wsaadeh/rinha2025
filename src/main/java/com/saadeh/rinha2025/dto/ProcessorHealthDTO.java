package com.saadeh.rinha2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ProcessorHealthDTO {
    private boolean failing;
    private int minResponseTime;
}
