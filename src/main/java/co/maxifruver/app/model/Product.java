package co.maxifruver.app.model;

import java.math.BigDecimal;

/** Representa un producto del catálogo asociado a una categoría. */
public class Product {
    private final int id;
    private final int categoryId;
    private final String categoryName;
    private final String name;
    private final String description;
    private final String saleUnit;
    private final BigDecimal price;
    private final boolean available;

    public Product(int id, int categoryId, String categoryName, String name, String description,
                   String saleUnit, BigDecimal price, boolean available) {
        this.id = id; this.categoryId = categoryId; this.categoryName = categoryName;
        this.name = name; this.description = description; this.saleUnit = saleUnit;
        this.price = price; this.available = available;
    }
    public int getId() { return id; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getSaleUnit() { return saleUnit; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
}
