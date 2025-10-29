package com.examen.hexagonal.application.componentA;

/**
 * 📝 Command - CreateProductCommand
 * Representa la intención de crear un nuevo producto en el sistema.
 * Encapsula todos los datos necesarios para la operación.
 */
public class CreateProductCommand {
    
    private final String name;
    private final String description;
    private final double price;
    private final String category;
    private final int initialStock;
    
    public CreateProductCommand(String name, String description, double price, 
                               String category, int initialStock) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.initialStock = initialStock;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public double getPrice() {
        return price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public int getInitialStock() {
        return initialStock;
    }
}