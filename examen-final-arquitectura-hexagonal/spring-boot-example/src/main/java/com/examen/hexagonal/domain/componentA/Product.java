package com.examen.hexagonal.domain.componentA;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 🛍️ Entidad de Dominio - Product
 * Representa un producto en el sistema de e-commerce.
 * Contiene lógica de negocio relacionada con productos y precios.
 * 
 * Principios aplicados:
 * - Rica en comportamiento (no solo getters/setters)
 * - Inmutable donde sea posible
 * - Validaciones de negocio en el constructor
 * - Sin dependencias de infraestructura
 */
public class Product {
    
    private final ProductId id;
    private String name;
    private String description;
    private Money price;
    private ProductCategory category;
    private int stockQuantity;
    private boolean isActive;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructor para crear nuevo producto
    public Product(String name, String description, Money price, ProductCategory category, int initialStock) {
        this.id = ProductId.generate();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isActive = true;
        
        this.changeName(name);
        this.changeDescription(description);
        this.changePrice(price);
        this.changeCategory(category);
        this.adjustStock(initialStock);
    }
    
    // Constructor para reconstruir desde persistencia
    public Product(ProductId id, String name, String description, Money price, 
                   ProductCategory category, int stockQuantity, boolean isActive,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "ProductId cannot be null");
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.isActive = isActive;
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt cannot be null");
    }
    
    // 🎯 LÓGICA DE NEGOCIO
    
    public void changeName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (newName.length() > 100) {
            throw new IllegalArgumentException("Product name cannot exceed 100 characters");
        }
        this.name = newName.trim();
        this.markAsUpdated();
    }
    
    public void changeDescription(String newDescription) {
        if (newDescription != null && newDescription.length() > 500) {
            throw new IllegalArgumentException("Product description cannot exceed 500 characters");
        }
        this.description = newDescription != null ? newDescription.trim() : null;
        this.markAsUpdated();
    }
    
    public void changePrice(Money newPrice) {
        if (newPrice == null) {
            throw new IllegalArgumentException("Product price cannot be null");
        }
        if (newPrice.equals(Money.zero())) {
            throw new IllegalArgumentException("Product price must be greater than zero");
        }
        this.price = newPrice;
        this.markAsUpdated();
    }
    
    public void changeCategory(ProductCategory newCategory) {
        this.category = Objects.requireNonNull(newCategory, "Product category cannot be null");
        this.markAsUpdated();
    }
    
    public Money calculateDiscountedPrice(Percentage discountPercentage) {
        if (discountPercentage == null) {
            throw new IllegalArgumentException("Discount percentage cannot be null");
        }
        
        Money discountAmount = this.price.applyPercentage(discountPercentage);
        return this.price.subtract(discountAmount);
    }
    
    public void adjustStock(int quantity) {
        if (this.stockQuantity + quantity < 0) {
            throw new IllegalStateException("Cannot reduce stock below zero. Current: " + 
                                          this.stockQuantity + ", trying to adjust: " + quantity);
        }
        this.stockQuantity += quantity;
        this.markAsUpdated();
    }
    
    public void reserveStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reserve quantity must be positive");
        }
        if (!isAvailable()) {
            throw new IllegalStateException("Cannot reserve stock for inactive product");
        }
        if (this.stockQuantity < quantity) {
            throw new IllegalStateException("Insufficient stock. Available: " + 
                                          this.stockQuantity + ", requested: " + quantity);
        }
        this.adjustStock(-quantity);
    }
    
    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restore quantity must be positive");
        }
        this.adjustStock(quantity);
    }
    
    public boolean isAvailable() {
        return this.isActive && this.stockQuantity > 0;
    }
    
    public boolean isInStock(int requiredQuantity) {
        return this.stockQuantity >= requiredQuantity;
    }
    
    public void activate() {
        this.isActive = true;
        this.markAsUpdated();
    }
    
    public void deactivate() {
        this.isActive = false;
        this.markAsUpdated();
    }
    
    private void markAsUpdated() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // 📖 GETTERS (Read-only access)
    
    public ProductId getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public Money getPrice() {
        return price;
    }
    
    public ProductCategory getCategory() {
        return category;
    }
    
    public int getStockQuantity() {
        return stockQuantity;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("Product{id=%s, name='%s', price=%s, stock=%d, active=%s}", 
                           id, name, price, stockQuantity, isActive);
    }
}

/**
 * 📂 Enum - ProductCategory
 * Categorías disponibles para productos
 */
enum ProductCategory {
    ELECTRONICS("Electronics"),
    CLOTHING("Clothing"),
    BOOKS("Books"),
    HOME_GARDEN("Home & Garden"),
    SPORTS("Sports"),
    TOYS("Toys"),
    AUTOMOTIVE("Automotive"),
    HEALTH_BEAUTY("Health & Beauty"),
    OTHER("Other");
    
    private final String displayName;
    
    ProductCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}