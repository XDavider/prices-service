package com.eecommerce.prices_service.controller;

import com.eecommerce.prices_service.api.PricesApi;
import com.eecommerce.prices_service.dto.PriceResponseDTO;
import com.eecommerce.prices_service.service.PriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
public class PriceController implements PricesApi {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @Override
    public ResponseEntity<PriceResponseDTO> getPrice(
            LocalDateTime applicationDate,
            Long productId,
            Long brandId) {

        PriceResponseDTO response = priceService.getApplicablePrice(applicationDate, productId, brandId);
        return ResponseEntity.ok(response);
    }
}