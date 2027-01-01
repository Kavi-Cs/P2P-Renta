package com.example.p2prentalapp;

import com.google.firebase.firestore.Exclude;

public class Booking {

    private String bookingId;
    private String itemId;
    private String renterId;
    private String ownerId;
    private String itemName;
    private String itemTitle;
    private Object itemPrice;
    private Object totalPrice;
    private Object durationDays;

    private String status;
    private String bookingDate;
    private String startDate;
    private String endDate;
    private String paymentStatus;
    private String paymentMethod;
    private String paymentSlipUrl;

    public Booking() {
    }

    public Booking(String bookingId, String itemId, String renterId, String ownerId, String itemName, String itemTitle, Object itemPrice, Object totalPrice, String status, String bookingDate, String startDate, String endDate, Object durationDays, String paymentStatus, String paymentMethod, String paymentSlipUrl) {
        this.bookingId = bookingId;
        this.itemId = itemId;
        this.renterId = renterId;
        this.ownerId = ownerId;
        this.itemName = itemName;
        this.itemTitle = itemTitle;
        this.itemPrice = itemPrice;
        this.totalPrice = totalPrice;
        this.status = status;
        this.bookingDate = bookingDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.durationDays = durationDays;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
        this.paymentSlipUrl = paymentSlipUrl;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getRenterId() { return renterId; }
    public void setRenterId(String renterId) { this.renterId = renterId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getItemTitle() { return itemTitle; }
    public void setItemTitle(String itemTitle) { this.itemTitle = itemTitle; }

    public Object getItemPrice() { return itemPrice; }
    public void setItemPrice(Object itemPrice) { this.itemPrice = itemPrice; }

    public Object getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Object totalPrice) { this.totalPrice = totalPrice; }

    public Object getDurationDays() { return durationDays; }
    public void setDurationDays(Object durationDays) { this.durationDays = durationDays; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentSlipUrl() { return paymentSlipUrl; }
    public void setPaymentSlipUrl(String paymentSlipUrl) { this.paymentSlipUrl = paymentSlipUrl; }

    @Exclude
    public Double getItemPriceAsDouble() {
        if (itemPrice == null) return null;
        if (itemPrice instanceof Number) {
            return ((Number) itemPrice).doubleValue();
        }
        if (itemPrice instanceof String) {
            try { return Double.parseDouble((String) itemPrice); } catch (Exception e) { return null; }
        }
        return null;
    }
    @Exclude
    public Double getTotalPriceAsDouble() {
        if (totalPrice == null) return null;
        if (totalPrice instanceof Number) {
            return ((Number) totalPrice).doubleValue();
        }
        if (totalPrice instanceof String) {
            try { return Double.parseDouble((String) totalPrice); } catch (Exception e) { return null; }
        }
        return null;
    }
    @Exclude
    public String getDurationDaysAsString() {
        if (durationDays == null) return "0";
        return String.valueOf(durationDays);
    }
}