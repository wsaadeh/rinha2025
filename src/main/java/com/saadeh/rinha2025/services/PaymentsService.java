package com.saadeh.rinha2025.services;

import com.saadeh.rinha2025.dto.PaymentsDTO;
import com.saadeh.rinha2025.dto.PaymentsProcessorDTO;
import com.saadeh.rinha2025.dto.PaymentsSummaryDTO;
import com.saadeh.rinha2025.dto.ProcessorHealthDTO;
import com.saadeh.rinha2025.entities.PayService;
import com.saadeh.rinha2025.entities.Payments;
import com.saadeh.rinha2025.repositories.PaymentsRepository;
import com.saadeh.rinha2025.services.exceptions.RinhaException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentsService {

    @Autowired
    PaymentsRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    private ProcessorHealthDTO defaultHealth;
    private ProcessorHealthDTO fallbackHealth;

    private LocalTime nextRun = LocalTime.MIN;
    private LocalTime nextRunFallback = LocalTime.MIN;

    @Value("${default.processor.url}")
    private String defaultService;

    @Value("${fallback.processor.url}")
    private String fallbackService;

    public ProcessorHealthDTO getProcessorHealth(PayService payService) {

        try {

            String baseUrl = switch (payService) {
                case FALLBACK -> fallbackService;//"http://localhost:8002";
                default -> defaultService;//"http://localhost:8001";
            };

            ResponseEntity<ProcessorHealthDTO> response = restTemplate.exchange(
                    String.format("%s/payments/service-health", baseUrl),
                    HttpMethod.GET,
                    null,
                    ProcessorHealthDTO.class
            );
            return response.getBody();
        } catch (RestClientException e) {
            throw new RinhaException("Health => " + e.getMessage());
        }
    }

    @Scheduled(fixedDelay = 5000) // waits 5s AFTER the last execution finishes
    @PostConstruct
    public void refreshHealth() {
        try {
            defaultHealth = getProcessorHealth(PayService.DEFAULT);
        } catch (Exception e) {
            defaultHealth = null;
        }
        try {
            fallbackHealth = getProcessorHealth(PayService.FALLBACK);
        } catch (Exception e) {
            fallbackHealth = null;
        }
    }

    public PaymentsProcessorDTO sendPayment(PaymentsDTO dto) {
        try {
            // 1.Build the request body
            PaymentsProcessorDTO body = new PaymentsProcessorDTO(
                    dto.getCorrelationId(),
                    dto.getAmount(),
                    dto.getRequestAt());
            // 2. Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            //3. Wrap body + headers into HttpEntity
            HttpEntity<PaymentsProcessorDTO> entity = new HttpEntity<>(body, headers);

            //4.Make the POST call
            ResponseEntity<PaymentsProcessorDTO> response = restTemplate.exchange(
                    String.format("%s/payments", defaultService),
                    HttpMethod.POST,
                    entity,
                    PaymentsProcessorDTO.class //expected response type
            );
            return response.getBody();
        } catch (RestClientException e) {
            throw new RinhaException("Default Payment=> " + e.getMessage());
        }


    }

    public PaymentsProcessorDTO sendPaymentFallback(PaymentsDTO dto) {
        try {
            // 1.Build the request body
            PaymentsProcessorDTO body = new PaymentsProcessorDTO(
                    dto.getCorrelationId(),
                    dto.getAmount(),
                    dto.getRequestAt());
            // 2. Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            //3. Wrap body + headers into HttpEntity
            HttpEntity<PaymentsProcessorDTO> entity = new HttpEntity<>(body, headers);
            //4.Make the POST call
            ResponseEntity<PaymentsProcessorDTO> response = restTemplate.exchange(
                    String.format("%s/payments", fallbackService),
                    HttpMethod.POST,
                    entity,
                    PaymentsProcessorDTO.class //expected response type
            );
            return response.getBody();
        } catch (RestClientException e) {
            throw new RinhaException("Fallback payment => " + e.getMessage());
        }
    }


    @Transactional
    public PaymentsDTO insert(PaymentsDTO dto) throws Exception {

        if (dto.getCorrelationId() == null) {
            dto.setCorrelationId(UUID.randomUUID());
        }
        if (dto.getRequestAt() == null) {
            dto.setRequestAt(Instant.now());
        }
        if (dto.getPayService() == null) {
            dto.setPayService(PayService.DEFAULT);
        }

        try {
            if (defaultHealth == null) {
                PaymentsProcessorDTO fallbackDTO = sendPaymentFallback(dto);
                dto.setPayService(PayService.FALLBACK);
            } else if (fallbackHealth == null) {
                PaymentsProcessorDTO defaultDTO = sendPayment(dto);
                dto.setPayService(PayService.DEFAULT);
            } else {
                if (!defaultHealth.isFailing()) {
                    PaymentsProcessorDTO defaultDTO = sendPayment(dto);
                } else {
                    PaymentsProcessorDTO fallbackDTO = sendPaymentFallback(dto);
                    dto.setPayService(PayService.FALLBACK);
                }
            }
        } catch (RinhaException e) {
            if (dto.getPayService() == PayService.DEFAULT) {
                sendPaymentFallback(dto);
                dto.setPayService(PayService.FALLBACK);
            }else{
                sendPayment(dto);
                dto.setPayService(PayService.DEFAULT);
            }
        }

        Payments entity = new Payments();
        copyDtoToEntity(dto, entity);
        entity = repository.save(entity);
        return new PaymentsDTO(entity);

    }

    @Transactional(readOnly = true)
    public Map<String, PaymentsSummaryDTO> summaryListFiltered(Instant from, Instant to) {
        Map<String, PaymentsSummaryDTO> resultMap = new HashMap<>();

        resultMap.put("default", new PaymentsSummaryDTO(0.00, 0L));
        resultMap.put("fallback", new PaymentsSummaryDTO(0.00, 0L));


        repository.summaryFiltered(from,to)
                .stream()
                .forEach(p -> resultMap.put(
                        p.getPayService().toLowerCase(),
                        new PaymentsSummaryDTO(
                                p.getTotalAmount(),
                                p.getTotalRequests()
                        )
                ));

        return resultMap;
    }

    @Transactional(readOnly = true)
    public Map<String, PaymentsSummaryDTO> summaryList() {
        Map<String, PaymentsSummaryDTO> resultMap = new HashMap<>();

        resultMap.put("default", new PaymentsSummaryDTO(0.00, 0L));
        resultMap.put("fallback", new PaymentsSummaryDTO(0.00, 0L));


        repository.summary()
                .stream()
                .forEach(p -> resultMap.put(
                        p.getPayService().toLowerCase(),
                        new PaymentsSummaryDTO(
                                p.getTotalAmount(),
                                p.getTotalRequests()
                        )
                ));

        return resultMap;
    }

    private void copyDtoToEntity(PaymentsDTO dto, Payments entity) {
        entity.setCorrelationId(dto.getCorrelationId());
        entity.setAmount(dto.getAmount());
        entity.setRequestAt(dto.getRequestAt());
        entity.setPayService(dto.getPayService());
    }
}
