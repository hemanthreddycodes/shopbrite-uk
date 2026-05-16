package com.shopbrite.dto;

import java.math.BigDecimal;

public class ProductSummaryResponse {

    private Long id;
    private String name;
    private BigDecimal price;
    private String categoryName;
    private String imageUrl;

    // Constructor
    public ProductSummaryResponse() {}

    public ProductSummaryResponse(Long id, String name, BigDecimal price,
                                  String categoryName, String imageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.categoryName = categoryName;
        this.imageUrl = imageUrl;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}