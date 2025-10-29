package com.examen.hexagonal.domain.componentA;

import java.util.List;
import java.util.Optional;

/**
 * 🔌 Puerto Primario - ProductService
 * Define el contrato para operaciones relacionadas con productos.
 * Este puerto será implementado por la capa de aplicación.
 * 
 * Características:
 * - Interface definida en el dominio
 * - Orientada a casos de uso de negocio
 * - Independiente de tecnología
 * - Estable ante cambios de infraestructura
 */
public interface ProductService {
    
    /**
     * Crea un nuevo producto en el sistema
     */
    Product createProduct(String name, String description, Money price, 
                         ProductCategory category, int initialStock);
    
    /**
     * Busca un producto por su identificador único
     */
    Optional<Product> findProductById(ProductId productId);
    
    /**
     * Busca productos por nombre (búsqueda parcial)
     */
    List<Product> findProductsByName(String namePattern);
    
    /**
     * Busca productos por categoría
     */
    List<Product> findProductsByCategory(ProductCategory category);
    
    /**
     * Obtiene todos los productos disponibles (activos y con stock)
     */
    List<Product> findAvailableProducts();
    
    /**
     * Obtiene todos los productos del sistema
     */
    List<Product> findAllProducts();
    
    /**
     * Actualiza la información básica de un producto
     */
    Product updateProduct(ProductId productId, String name, String description, 
                         Money price, ProductCategory category);
    
    /**
     * Ajusta el stock de un producto (puede ser positivo o negativo)
     */
    Product adjustProductStock(ProductId productId, int quantityAdjustment);
    
    /**
     * Reserva stock para una venta (reduce el stock disponible)
     */
    Product reserveProductStock(ProductId productId, int quantity);
    
    /**
     * Restaura stock cuando se cancela una reserva
     */
    Product restoreProductStock(ProductId productId, int quantity);
    
    /**
     * Activa un producto (lo hace disponible para venta)
     */
    Product activateProduct(ProductId productId);
    
    /**
     * Desactiva un producto (lo hace no disponible para venta)
     */
    Product deactivateProduct(ProductId productId);
    
    /**
     * Elimina un producto del sistema (soft delete)
     */
    void deleteProduct(ProductId productId);
    
    /**
     * Calcula el precio con descuento para un producto
     */
    Money calculateDiscountedPrice(ProductId productId, Percentage discountPercentage);
    
    /**
     * Verifica si un producto tiene stock suficiente
     */
    boolean hasInStock(ProductId productId, int requiredQuantity);
}