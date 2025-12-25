package com.crypto.etl.client.dto.coinpaprika;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoinPaprikaCoinResponse {

    private String id;
    private String name;
    private String symbol;
    private Integer rank;

    @JsonProperty("is_new")
    private Boolean isNew;

    @JsonProperty("is_active")
    private Boolean isActive;

    private String type;
}
