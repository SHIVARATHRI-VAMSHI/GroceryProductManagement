package com.demo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One inventory record; quantity is measured in whole units/packs. */
public class Product {
    private int id, quantity;
    private String name, category;
    private BigDecimal price;
    private LocalDate expiryDate;

    public int getId() {
        return id;
    }

    public void setId(int v) {
        id = v;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String v) {
        category = v;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal v) {
        price = v;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int v) {
        quantity = v;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate v) {
        expiryDate = v;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public String getStatus() {
        return isExpired()
                ? "Expired"
                : !expiryDate.isAfter(LocalDate.now().plusDays(7)) ? "Expiring soon" : "Fresh";
    }

    public BigDecimal getStockValue() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
