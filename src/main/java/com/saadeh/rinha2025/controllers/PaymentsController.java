package com.saadeh.rinha2025.controllers;

import com.saadeh.rinha2025.dto.PaymentsDTO;
import com.saadeh.rinha2025.dto.PaymentsSummaryDTO;
import com.saadeh.rinha2025.services.PaymentsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Optional;

@RestController
public class PaymentsController {

    @Autowired
    private PaymentsService service;

    @PostMapping(value = "/payments")
    public ResponseEntity<PaymentsDTO> insert(@Valid @RequestBody PaymentsDTO dto) throws Exception {
        dto = service.insert(dto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(dto.getCorrelationId())
                .toUri();
        return ResponseEntity.created(uri).body(dto);
    }

    @GetMapping(value = "/payments-summary")
    public ResponseEntity<Map<String, PaymentsSummaryDTO>> summaryList(
            @RequestParam(name = "from", required = false) String from,
            @RequestParam(name = "to", required = false) String to){

        Instant fromInstant = Instant.EPOCH;
        Instant toInstant = Instant.now();

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try {
            if (from != null) {
                fromInstant = Instant.parse(from);
            }
            if (to != null) {
                toInstant = Instant.parse(to);
            }
        }catch (DateTimeParseException e ){
            LocalDateTime ldt = LocalDateTime.parse(from,dtf);

            if (!from.isEmpty()){
                fromInstant = ldt.toInstant(ZoneOffset.UTC);
            }

            ldt = LocalDateTime.parse(to,dtf);

            if (!to.isEmpty()){
                toInstant = ldt.toInstant(ZoneOffset.UTC);
            }
        }

//        return ResponseEntity.ok(service.summaryList());
        return ResponseEntity.ok(service.summaryListFiltered(fromInstant,toInstant));

    }

}
