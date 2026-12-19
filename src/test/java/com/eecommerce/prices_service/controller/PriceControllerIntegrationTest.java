package com.eecommerce.prices_service.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PriceControllerIntegrationTest {

    private static final String PRICES_URL = "/api/v1/prices";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Test 1: 2020-06-14 10:00 -> tarifa 1, precio 35.50 EUR")
    void shouldReturnTariff1ForJune14At1000() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(1))
                .andExpect(jsonPath("$.price").value(35.50))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("Test 2: 2020-06-14 16:00 -> tarifa 2 (mayor prioridad), precio 25.45 EUR")
    void shouldReturnTariff2ForJune14At1600() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T16:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(2))
                .andExpect(jsonPath("$.price").value(25.45))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("Test 3: 2020-06-14 21:00 -> tarifa 1, precio 35.50 EUR")
    void shouldReturnTariff1ForJune14At2100() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T21:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(1))
                .andExpect(jsonPath("$.price").value(35.50))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("Test 4: 2020-06-15 10:00 -> tarifa 3, precio 30.50 EUR")
    void shouldReturnTariff3ForJune15At1000() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-15T10:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(3))
                .andExpect(jsonPath("$.price").value(30.50))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("Test 5: 2020-06-16 21:00 -> tarifa 4, precio 38.95 EUR")
    void shouldReturnTariff4ForJune16At2100() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-16T21:00:00")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(4))
                .andExpect(jsonPath("$.price").value(38.95))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("Error 404: devuelve Not Found cuando no existe tarifa aplicable")
    void shouldReturn404WhenNoPriceFound() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "99999")
                .param("brandId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Error 400: devuelve Bad Request cuando el formato de fecha es inválido")
    void shouldReturn400WhenDateFormatIsInvalid() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "fecha-invalida")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}