package com.crypto.etl.service;

import com.crypto.etl.client.dto.coingecko.CoinGeckoMarketResponse;
import com.crypto.etl.client.dto.coinpaprika.CoinPaprikaTickerResponse;
import com.crypto.etl.model.CryptoPrice;
import com.crypto.etl.model.Cryptocurrency;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class DataTransformationService {

    public Cryptocurrency transformCoinGeckoToCryptocurrency(CoinGeckoMarketResponse market) {
        return Cryptocurrency.builder()
                .symbol(market.getSymbol().toUpperCase())
                .name(market.getName())
                .coinId(market.getId())
                .marketCapRank(market.getMarketCapRank())
                .logoUrl(market.getImage())
                .isActive(true)
                .build();
    }

    public CryptoPrice transformCoinGeckoToPrice(
            CoinGeckoMarketResponse market,
            Cryptocurrency cryptocurrency,
            LocalDateTime timestamp) {

        return CryptoPrice.builder()
                .cryptocurrency(cryptocurrency)
                .priceUsd(market.getCurrentPrice())
                .marketCapUsd(market.getMarketCap())
                .volume24hUsd(market.getTotalVolume())
                .circulatingSupply(market.getCirculatingSupply())
                .totalSupply(market.getTotalSupply())
                .maxSupply(market.getMaxSupply())
                .percentChange24h(market.getPriceChangePercentage24h())
                .dataSource(CryptoPrice.DataSource.COINGECKO)
                .timestamp(timestamp)
                .build();
    }

    public CryptoPrice transformCoinPaprikaToPrice(
            CoinPaprikaTickerResponse ticker,
            Cryptocurrency cryptocurrency,
            LocalDateTime timestamp) {

        CryptoPrice.CryptoPriceBuilder builder = CryptoPrice.builder()
                .cryptocurrency(cryptocurrency)
                .circulatingSupply(ticker.getCirculatingSupply())
                .totalSupply(ticker.getTotalSupply())
                .maxSupply(ticker.getMaxSupply())
                .dataSource(CryptoPrice.DataSource.COINPAPRIKA)
                .timestamp(timestamp);

        // Extract USD quote data
        if (ticker.getQuotes() != null && ticker.getQuotes().getUsd() != null) {
            CoinPaprikaTickerResponse.UsdQuote usd = ticker.getQuotes().getUsd();
            builder.priceUsd(usd.getPrice())
                    .marketCapUsd(usd.getMarketCap())
                    .volume24hUsd(usd.getVolume24h())
                    .percentChange1h(usd.getPercentChange1h())
                    .percentChange24h(usd.getPercentChange24h())
                    .percentChange7d(usd.getPercentChange7d());
        }

        return builder.build();
    }
}
