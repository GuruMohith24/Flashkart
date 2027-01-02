package com.mohith.flashkart.dto;

import java.io.Serializable;
import java.math.BigDecimal;



public record ProductResponse(Long id, String name, BigDecimal price, Integer stockQuantity) implements Serializable {

    
}
