package com.crypto.etl.service;

import com.crypto.etl.client.CoinGeckoClient;
import com.crypto.etl.client.CoinPaprikaClient;
import com.crypto.etl.client.dto.coingecko.CoinGeckoMarketResponse;
import com.crypto.etl.client.dto.coinpaprika.CoinPaprikaTickerResponse;
import com.crypto.etl.model.Cryptocurrency;
import com.crypto.etl.repository.CryptoPriceRepository;
import com.crypto.etl.repository.CryptocurrencyRepository;
import com.crypto.etl.repository.IngestionFailureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataIngestionServiceTest {

    @Mock
    private CoinPaprikaClient coinPaprikaClient;

    @Mock
    private CoinGeckoClient coinGeckoClient;

    @Mock
    private CryptocurrencyRepository cryptocurrencyRepository;

    @Mock
    private CryptoPriceRepository cryptoPriceRepository;

    @Mock
    private IngestionFailureRepository ingestionFailureRepository;

    @Mock
    private DataTransformationService transformationService;

    @InjectMocks
    private DataIngestionService dataIngestionService;

    private CoinGeckoMarketResponse mockGeckoMarket;
    private CoinPaprikaTickerResponse mockPaprikaTicker;
    private Cryptocurrency mockCrypto;

    @BeforeEach
    void setUp() {
        // Setup mock data
        mockGeckoMarket = new CoinGeckoMarketResponse();
        mockGeckoMarket.setId("bitcoin");
        mockGeckoMarket.setSymbol("btc");
        mockGeckoMarket.setName("Bitcoin");
        mockGeckoMarket.setCurrentPrice(BigDecimal.valueOf(45000));
        mockGeckoMarket.setMarketCapRank(1);

        mockPaprikaTicker = new CoinPaprikaTickerResponse();
        mockPaprikaTicker.setId("btc-bitcoin");
        mockPaprikaTicker.setSymbol("BTC");
        mockPaprikaTicker.setName("Bitcoin");

        mockCrypto = Cryptocurrency.builder()
                .id(1L)
                .symbol("BTC")
                .name("Bitcoin")
                .marketCapRank(1)
                .isActive(true)
                .build();
    }

    @Test
    void testIngestCryptocurrencyData_Success() {
        // Arrange
        when(coinGeckoClient.getTopMarkets(anyInt())).thenReturn(List.of(mockGeckoMarket));
        when(transformationService.transformCoinGeckoToCryptocurrency(any()))
                .thenReturn(mockCrypto);
        when(cryptocurrencyRepository.findBySymbol(anyString())).thenReturn(Optional.empty());
        when(cryptocurrencyRepository.save(any())).thenReturn(mockCrypto);

        // Act
        dataIngestionService.ingestCryptocurrencyData();

        // Assert
        verify(coinGeckoClient, times(1)).getTopMarkets(anyInt());
        verify(cryptocurrencyRepository, times(1)).save(any(Cryptocurrency.class));
    }

    @Test
    void testIngestCryptocurrencyData_UpdateExisting() {
        // Arrange
        when(coinGeckoClient.getTopMarkets(anyInt())).thenReturn(List.of(mockGeckoMarket));
        when(transformationService.transformCoinGeckoToCryptocurrency(any()))
                .thenReturn(mockCrypto);
        when(cryptocurrencyRepository.findBySymbol(anyString())).thenReturn(Optional.of(mockCrypto));
        when(cryptocurrencyRepository.save(any())).thenReturn(mockCrypto);

        // Act
        dataIngestionService.ingestCryptocurrencyData();

        // Assert
        verify(cryptocurrencyRepository, times(1)).save(any(Cryptocurrency.class));
    }

    @Test
    void testIngestPriceData_Success() {
        // Arrange
        when(cryptocurrencyRepository.findByIsActiveTrue()).thenReturn(List.of(mockCrypto));
        when(coinGeckoClient.getTopMarkets(anyInt())).thenReturn(List.of(mockGeckoMarket));
        when(coinPaprikaClient.getTickers()).thenReturn(List.of(mockPaprikaTicker));
        when(cryptocurrencyRepository.findBySymbol(anyString())).thenReturn(Optional.of(mockCrypto));
        when(cryptoPriceRepository.existsByCryptocurrencyAndTimestampAndDataSource(any(), any(), any()))
                .thenReturn(false);

        // Act
        dataIngestionService.ingestPriceData();

        // Assert
        verify(coinGeckoClient, times(1)).getTopMarkets(anyInt());
        verify(coinPaprikaClient, times(1)).getTickers();
    }
}
