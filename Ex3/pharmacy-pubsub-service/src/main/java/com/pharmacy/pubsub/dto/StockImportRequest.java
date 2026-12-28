package com.pharmacy.pubsub.dto;

public class StockImportRequest {

    private String medicineName;
    private int quantity;

    public StockImportRequest() {
    }

    public StockImportRequest(String medicineName, int quantity) {
        this.medicineName = medicineName;
        this.quantity = quantity;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
