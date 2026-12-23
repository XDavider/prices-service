package com.eecommerce.prices_service.controller;

import com.eecommerce.prices_service.dto.PriceResponseDTO;
import com.eecommerce.prices_service.service.PriceService;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/prices")
@Validated
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping
    public ResponseEntity<PriceResponseDTO> getPrice(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime applicationDate,
            @RequestParam @Positive(message = "productId must be greater than 0") Long productId,
            @RequestParam @Positive(message = "brandId must be greater than 0") Long brandId) {

        PriceResponseDTO response = priceService.getApplicablePrice(applicationDate, productId, brandId);
        return ResponseEntity.ok(response);
    }
}