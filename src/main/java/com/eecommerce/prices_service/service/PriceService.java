package com.eecommerce.prices_service.service;

import com.eecommerce.prices_service.dto.PriceResponseDTO;
import com.eecommerce.prices_service.exception.PriceNotFoundException;
import com.eecommerce.prices_service.model.Price;
import com.eecommerce.prices_service.repository.PriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

@Service
public class PriceService {

    private static final Logger log = LoggerFactory.getLogger(PriceService.class);

    private final PriceRepository priceRepository;

    public PriceService(PriceRepository priceRepository) {
        this.priceRepository = priceRepository;
    }

    @Transactional(readOnly = true)
    public PriceResponseDTO getApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId) {
        log.debug("Searching applicable price for productId={}, brandId={}, applicationDate={}",
                productId, brandId, applicationDate);

        return priceRepository.findTopApplicablePrice(productId, brandId, applicationDate)
                .map(price -> {
                    log.info("Applicable price found: priceList={}, price={} {}, productId={}, brandId={}",
                            price.getPriceList(), price.getPrice(), price.getCurr(), productId, brandId);
                    return toDto(price);
                })
                .orElseThrow(() -> {
                    log.warn("No applicable price found for productId={}, brandId={}, applicationDate={}",
                            productId, brandId, applicationDate);
                    return new PriceNotFoundException(
                            "No applicable price found for product %d, brand %d at %s"
                                    .formatted(productId, brandId, applicationDate));
                });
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