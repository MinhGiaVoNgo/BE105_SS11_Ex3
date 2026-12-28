package com.pharmacy.pubsub.dto;

public class PharmacyAlert {

    private String type;
    private String message;

    public PharmacyAlert() {
    }

    public PharmacyAlert(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "PharmacyAlert{type='" + type + "', message='" + message + "'}";
    }
}
