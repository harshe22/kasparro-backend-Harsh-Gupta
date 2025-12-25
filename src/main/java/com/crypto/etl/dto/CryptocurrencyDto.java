package com.crypto.etl.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptocurrencyDto {

    private Long id;
    private String symbol;
    private String name;
    private String coinId;
    private Integer marketCapRank;
    private String description;
    private String logoUrl;
    private String websiteUrl;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
