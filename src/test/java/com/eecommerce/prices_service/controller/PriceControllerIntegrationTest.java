package com.eecommerce.prices_service.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Test 1: 14 Jun 10:00, 2020-06-14T10:00:00, 1, 2020-06-14T00:00:00, 2020-12-31T23:59:59, 35.50",
            "Test 2: 14 Jun 16:00, 2020-06-14T16:00:00, 2, 2020-06-14T15:00:00, 2020-06-14T18:30:00, 25.45",
            "Test 3: 14 Jun 21:00, 2020-06-14T21:00:00, 1, 2020-06-14T00:00:00, 2020-12-31T23:59:59, 35.50",
            "Test 4: 15 Jun 10:00, 2020-06-15T10:00:00, 3, 2020-06-15T00:00:00, 2020-06-15T11:00:00, 30.50",
            "Test 5: 16 Jun 21:00, 2020-06-16T21:00:00, 4, 2020-06-15T16:00:00, 2020-12-31T23:59:59, 38.95"
    })
    @DisplayName("Escenarios del enunciado comprobando todos los campos")
    void shouldReturnExpectedPriceForAllScenarios(
            String scenario,
            String applicationDate,
            int expectedPriceList,
            String expectedStartDate,
            String expectedEndDate,
            double expectedPrice) throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", applicationDate)
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(expectedPriceList))
                .andExpect(jsonPath("$.startDate").value(expectedStartDate))
                .andExpect(jsonPath("$.endDate").value(expectedEndDate))
                .andExpect(jsonPath("$.price").value(expectedPrice))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @ParameterizedTest(name = "Límite: {0}")
    @CsvSource({
            "Inicio exacto tarifa 2, 2020-06-14T15:00:00, 2, 25.45",
            "Fin exacto tarifa 2,    2020-06-14T18:30:00, 2, 25.45",
            "1s tras fin tarifa 2,   2020-06-14T18:30:01, 1, 35.50"
    })
    @DisplayName("Casos límite de fechas de vigencia")
    void shouldRespectInclusiveDateBoundaries(
            String boundaryCase,
            String applicationDate,
            int expectedPriceList,
            double expectedPrice) throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", applicationDate)
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priceList").value(expectedPriceList))
                .andExpect(jsonPath("$.price").value(expectedPrice));
    }

    @Test
    @DisplayName("Error 404: fecha anterior a cualquier tarifa")
    void shouldReturn404WhenDateIsBeforeAnyTariff() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-13T23:59:59")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Price Not Found"))
                .andExpect(jsonPath("$.instance").value(PRICES_URL))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    @DisplayName("Error 404: producto inexistente")
    void shouldReturn404WhenNoPriceFound() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "99999")
                .param("brandId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Price Not Found"))
                .andExpect(jsonPath("$.instance").value(PRICES_URL));
    }

    @ParameterizedTest(name = "ID inválido: productId={0}, brandId={1}")
    @CsvSource({
            "0,  1",
            "-1, 1",
            "35455, 0",
            "35455, -2"
    })
    @DisplayName("Error 400: identificadores negativos o cero")
    void shouldReturn400WhenIdsAreNotPositive(String productId, String brandId) throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", productId)
                .param("brandId", brandId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid Request Parameters"))
                .andExpect(jsonPath("$.instance").value(PRICES_URL));
    }

    @Test
    @DisplayName("Error 400: fecha con formato inválido")
    void shouldReturn400WhenDateFormatIsInvalid() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "fecha-invalida")
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid Request Parameters"));
    }

    @Test
    @DisplayName("Error 400: falta applicationDate")
    void shouldReturn400WhenApplicationDateIsMissing() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("productId", "35455")
                .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Error 400: falta productId")
    void shouldReturn400WhenProductIdIsMissing() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Error 400: falta brandId")
    void shouldReturn400WhenBrandIdIsMissing() throws Exception {
        mockMvc.perform(get(PRICES_URL)
                .param("applicationDate", "2020-06-14T10:00:00")
                .param("productId", "35455"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Actuator health responde UP")
    void shouldReturnHealthUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}