package com.example.mediconnect;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String category;
    private int quantity;
    @Column(precision = 12, scale = 2)
    private BigDecimal cost;
    private String vendor;
    private LocalDate purchaseDate;

    public InventoryItem() {}

    public void set(String name, String category, int quantity, BigDecimal cost, String vendor, LocalDate purchaseDate) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.cost = cost;
        this.vendor = vendor;
        this.purchaseDate = purchaseDate;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public BigDecimal getCost() { return cost; }
    public String getVendor() { return vendor; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
}
