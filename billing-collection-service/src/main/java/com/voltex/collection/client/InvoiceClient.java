package com.voltex.collection.client;

import com.voltex.collection.dto.InvoiceDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
public class InvoiceClient {

    private final RestTemplate restTemplate;
    private final String invoiceServiceUrl;

    public InvoiceClient(RestTemplateBuilder builder, @Value("${invoice-service.url}") String url) {
        this.restTemplate = builder.build();
        this.invoiceServiceUrl = url;
    }

    public List<InvoiceDTO> getTargetInvoices() {
        String queryUrl = invoiceServiceUrl + "/api/invoices?status=OPEN,OVERDUE";
        log.info("Fetching target invoices from {}", queryUrl);
        try {
            ResponseEntity<List<InvoiceDTO>> response = restTemplate.exchange(
                    queryUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<InvoiceDTO>>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch invoices: {}", e.getMessage(), e);
            return List.of();
        }
    }
}
