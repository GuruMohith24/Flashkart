package com.mohith.flashkart.dto;

import java.time.Instant;
import java.util.Map;

public record ValidationErrorResponse(int status, Map<String, String> errors, Instant timestamp) {
    
}
