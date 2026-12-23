package com.eecommerce.prices_service.service;

import com.eecommerce.prices_service.dto.PriceResponseDTO;
import com.eecommerce.prices_service.exception.PriceNotFoundException;
import com.eecommerce.prices_service.model.Price;
import com.eecommerce.prices_service.repository.PriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PriceService {

    private final PriceRepository priceRepository;

    public PriceService(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }

    @Transactional(readOnly = true)
    public PriceResponseDTO getApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId) {
        return priceRepository.findTopApplicablePrice(productId, brandId, applicationDate)
                .map(this::toDto)
                .orElseThrow(() -> new PriceNotFoundException(
                        "No applicable price found for product %d, brand %d at %s"
                                .formatted(productId, brandId, applicationDate)));
    }

    private PriceResponseDTO toDto(Price price) {
        return new PriceResponseDTO()
                .productId(price.getProductId())
                .brandId(price.getBrandId())
                .priceList(price.getPriceList())
                .startDate(price.getStartDate())
                .endDate(price.getEndDate())
                .price(price.getPrice())
                .currency(price.getCurr());
    }
}