package com.examen.hexagonal.application.componentA;

import com.examen.hexagonal.domain.componentA.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * ⚙️ Servicio de Aplicación - ProductApplicationService
 * Implementa los casos de uso relacionados con productos.
 * Orquesta el dominio y coordina con la infraestructura.
 * 
 * Responsabilidades:
 * - Implementar casos de uso de negocio
 * - Coordinar entre dominio e infraestructura
 * - Manejar transacciones
 * - Validaciones a nivel de aplicación
 */
@Service
@Transactional
public class ProductApplicationService implements ProductService {
    
    private final ProductRepository productRepository;
    
    public ProductApplicationService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    @Override
    public Product createProduct(String name, String description, Money price, 
                                ProductCategory category, int initialStock) {
        
        // Validaciones a nivel de aplicación
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        
        // Crear entidad de dominio (aquí se ejecuta la lógica de dominio)
        Product product = new Product(name, description, price, category, initialStock);
        
        // Persistir usando el puerto secundario
        return productRepository.save(product);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findProductById(ProductId productId) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        return productRepository.findById(productId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Product> findProductsByName(String namePattern) {
        if (namePattern == null || namePattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Name pattern cannot be null or empty");
        }
        
        return productRepository.findByNameContaining(namePattern.trim());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Product> findProductsByCategory(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        
        return productRepository.findByCategory(category.name());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Product> findAvailableProducts() {
        return productRepository.findAvailableProducts();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }
    
    @Override
    public Product updateProduct(ProductId productId, String name, String description, 
                                Money price, ProductCategory category) {
        
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        // Buscar producto existente
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        // Aplicar cambios usando métodos del dominio
        if (name != null) {
            product.changeName(name);
        }
        if (description != null) {
            product.changeDescription(description);
        }
        if (price != null) {
            product.changePrice(price);
        }
        if (category != null) {
            product.changeCategory(category);
        }
        
        // Persistir cambios
        return productRepository.save(product);
    }
    
    @Override
    public Product adjustProductStock(ProductId productId, int quantityAdjustment) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        // Aplicar lógica de dominio
        product.adjustStock(quantityAdjustment);
        
        return productRepository.save(product);
    }
    
    @Override
    public Product reserveProductStock(ProductId productId, int quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        // Aplicar lógica de dominio para reserva
        product.reserveStock(quantity);
        
        return productRepository.save(product);
    }
    
    @Override
    public Product restoreProductStock(ProductId productId, int quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        // Aplicar lógica de dominio para restauración
        product.restoreStock(quantity);
        
        return productRepository.save(product);
    }
    
    @Override
    public Product activateProduct(ProductId productId) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        product.activate();
        
        return productRepository.save(product);
    }
    
    @Override
    public Product deactivateProduct(ProductId productId) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        product.deactivate();
        
        return productRepository.save(product);
    }
    
    @Override
    public void deleteProduct(ProductId productId) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found: " + productId);
        }
        
        productRepository.deleteById(productId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Money calculateDiscountedPrice(ProductId productId, Percentage discountPercentage) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (discountPercentage == null) {
            throw new IllegalArgumentException("Discount percentage cannot be null");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        // Delegar cálculo al dominio
        return product.calculateDiscountedPrice(discountPercentage);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasInStock(ProductId productId, int requiredQuantity) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (requiredQuantity <= 0) {
            throw new IllegalArgumentException("Required quantity must be positive");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        
        return product.isInStock(requiredQuantity);
    }
}

/**
 * ❌ Excepción de Dominio - ProductNotFoundException
 * Excepción específica cuando no se encuentra un producto.
 */
class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}