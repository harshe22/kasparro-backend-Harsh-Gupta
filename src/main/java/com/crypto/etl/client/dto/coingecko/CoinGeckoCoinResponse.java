package com.crypto.etl.client.dto.coingecko;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoinGeckoCoinResponse {

    private String id;
    private String symbol;
    private String name;
}
