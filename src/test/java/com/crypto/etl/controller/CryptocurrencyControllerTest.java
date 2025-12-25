package com.crypto.etl.controller;

import com.crypto.etl.model.Cryptocurrency;
import com.crypto.etl.repository.CryptocurrencyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CryptocurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CryptocurrencyRepository cryptocurrencyRepository;

    @Test
    void testGetAllCryptocurrencies() throws Exception {
        // Arrange
        Cryptocurrency crypto = Cryptocurrency.builder()
                .id(1L)
                .symbol("BTC")
                .name("Bitcoin")
                .marketCapRank(1)
                .isActive(true)
                .build();

        Page<Cryptocurrency> page = new PageImpl<>(List.of(crypto));
        when(cryptocurrencyRepository.findByIsActiveTrue(any(Pageable.class))).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/v1/cryptocurrencies")
                .param("page", "0")
                .param("size", "20")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].symbol").value("BTC"));
    }

    @Test
    void testGetCryptocurrencyBySymbol_Found() throws Exception {
        // Arrange
        Cryptocurrency crypto = Cryptocurrency.builder()
                .id(1L)
                .symbol("BTC")
                .name("Bitcoin")
                .marketCapRank(1)
                .isActive(true)
                .build();

        when(cryptocurrencyRepository.findBySymbol(anyString())).thenReturn(Optional.of(crypto));

        // Act & Assert
        mockMvc.perform(get("/api/v1/cryptocurrencies/BTC")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("BTC"))
                .andExpect(jsonPath("$.name").value("Bitcoin"));
    }

    @Test
    void testGetCryptocurrencyBySymbol_NotFound() throws Exception {
        // Arrange
        when(cryptocurrencyRepository.findBySymbol(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/v1/cryptocurrencies/INVALID")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }
}
