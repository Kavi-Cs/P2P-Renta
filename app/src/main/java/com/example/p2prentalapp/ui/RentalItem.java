package com.example.p2prentalapp.ui;

public class RentalItem {
    private String itemId;
    private String ownerId;
    private String name;
    private String category;
    private String description;
    private Object dailyRate;
    private String location;
    private String imageUrl;
    private String rating;
    private String status;
    public RentalItem() {
    }
    public RentalItem(String itemId, String ownerId, String name, String category, String description,
                      double dailyRate, String location, String imageUrl, String rating, String status) {
        this.itemId = itemId;
        this.ownerId = ownerId;
        this.name = name;
        this.category = category;
        this.description = description;
        this.dailyRate = dailyRate;
        this.location = location;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.status = status;
    }

    // Getters
    public String getItemId() { return itemId; }
    public String getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getDailyRate() {
        if (dailyRate instanceof Number) {
            return ((Number) dailyRate).doubleValue();
        } else if (dailyRate instanceof String) {
            try {
                return Double.parseDouble((String) dailyRate);
            } catch (Exception e) {
                return 0.0;
            }
        }
        return 0.0;
    }
    public void setDailyRate(Object dailyRate) {
        if (dailyRate instanceof Number) {
            this.dailyRate = ((Number) dailyRate).doubleValue();
        } else if (dailyRate instanceof String) {
            try {
                this.dailyRate = Double.parseDouble((String) dailyRate);
            } catch (Exception e) {
                this.dailyRate = 0.0;
            }
        }
    }
    public String getLocation() { return location; }
    public String getImageUrl() { return imageUrl; }
    public String getRating() { return rating; }
    public String getStatus() { return status; }

    // Setters
    public void setItemId(String itemId) { this.itemId = itemId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setRating(String rating) { this.rating = rating; }
    public void setStatus(String status) { this.status = status; }
}