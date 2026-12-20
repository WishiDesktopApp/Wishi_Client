/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.model;

import java.math.BigDecimal;

/**
 *
 * @author mohme
 */
public class WishCardData {
    
    private final int wishId;
    private final String itemName;
    private final BigDecimal price;
    private final String description;
    private final String imageUrl;
    private final String categoryName;
    private final String status;
    private final boolean revealed;   // true when the gift was revealed
    private final String giftedBy;    // used only when revealed (for example "Omar Tarek & Salma Hassan")

    public WishCardData(int wishId, String itemName, BigDecimal price, String description,
            String imageUrl, String categoryName, String status, boolean revealed, String giftedBy) {
        this.wishId = wishId;
        this.itemName = itemName;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.categoryName = categoryName;
        this.status = status;
        this.revealed = revealed;
        this.giftedBy = giftedBy;
    }

    public int getWishId() {
        return wishId;
    }

    public String getItemName() {
        return itemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getStatus() {
        return status;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public String getGiftedBy() {
        return giftedBy;
    }
    
}
