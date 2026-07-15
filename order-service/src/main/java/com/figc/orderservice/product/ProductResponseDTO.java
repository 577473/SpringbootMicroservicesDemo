package com.figc.orderservice.product;

public record ProductResponseDTO(Long id, String name, Double price, Integer availableQuantity) {
}
