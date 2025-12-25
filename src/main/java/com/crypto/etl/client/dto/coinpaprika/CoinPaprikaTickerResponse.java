package com.crypto.etl.client.dto.coinpaprika;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoinPaprikaTickerResponse {

    private String id;
    private String name;
    private String symbol;
    private Integer rank;

    @JsonProperty("circulating_supply")
    private BigDecimal circulatingSupply;

    @JsonProperty("total_supply")
    private BigDecimal totalSupply;

    @JsonProperty("max_supply")
    private BigDecimal maxSupply;

    private Quotes quotes;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Quotes {
        @JsonProperty("USD")
        private UsdQuote usd;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UsdQuote {
        private BigDecimal price;

        @JsonProperty("volume_24h")
        private BigDecimal volume24h;

        @JsonProperty("market_cap")
        private BigDecimal marketCap;

        @JsonProperty("percent_change_1h")
        private BigDecimal percentChange1h;

        @JsonProperty("percent_change_24h")
        private BigDecimal percentChange24h;

        @JsonProperty("percent_change_7d")
        private BigDecimal percentChange7d;
    }
}
