package com.automation.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Transaction(int id, int accountId, BigDecimal amount, String description, String type) {
}