package com.examen.hexagonal.domain.componentA;

import java.util.Objects;
import java.util.UUID;

/**
 * 🆔 Value Object - ProductId
 * Identifica de forma única un producto en el sistema.
 * Implementa el patrón Strongly Typed ID para evitar errores de parámetros.
 */
public class ProductId {
    
    private final String value;
    
    private ProductId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ProductId cannot be null or empty");
        }
        this.value = value.trim();
    }
    
    public static ProductId of(String value) {
        return new ProductId(value);
    }
    
    public static ProductId generate() {
        return new ProductId(UUID.randomUUID().toString());
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductId productId = (ProductId) o;
        return Objects.equals(value, productId.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "ProductId{" + value + "}";
    }
}