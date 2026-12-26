package com.example.smartexpiry;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ExpiryItem {
    private long id;
    private final String userEmail;
    private final String name;
    private final String category;
    private final String expiryDate; // YYYY-MM-DD
    private final int quantity;
    private final String barcode;

    public ExpiryItem(long id, String userEmail, String name, String category, String expiryDate, int quantity, String barcode) {
        this.id = id;
        this.userEmail = userEmail;
        this.name = name;
        this.category = category;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.barcode = barcode;
    }

    public ExpiryItem(long id, String userEmail, String name, String category, String expiryDate, int quantity) {
        this(id, userEmail, name, category, expiryDate, quantity, "");
    }

    public ExpiryItem(String userEmail, String name, String category, String expiryDate, int quantity, String barcode) {
        this.userEmail = userEmail;
        this.name = name;
        this.category = category;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.barcode = barcode;
    }

    public ExpiryItem(String userEmail, String name, String category, String expiryDate, int quantity) {
        this(userEmail, name, category, expiryDate, quantity, "");
    }

    public long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getBarcode() {
        return (barcode != null && !barcode.isEmpty()) ? barcode : "PROD-" + (id > 0 ? id : "NEW");
    }

    public String getStatusLabel() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate exp = LocalDate.parse(expiryDate, DateTimeFormatter.ISO_LOCAL_DATE);
            long days = ChronoUnit.DAYS.between(today, exp);
            if (exp.isBefore(today)) {
                return "🔴 Expired (" + Math.abs(days) + " days ago)";
            } else if (days <= 7) {
                return "🟡 " + (days == 0 ? "Expires Today" : days + " Days Left");
            } else {
                return "🟢 Fresh (" + days + " Days)";
            }
        } catch (Exception e) {
            return "🟢 Fresh";
        }
    }

    public boolean isExpired() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate exp = LocalDate.parse(expiryDate, DateTimeFormatter.ISO_LOCAL_DATE);
            return exp.isBefore(today);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isExpiringSoon() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate exp = LocalDate.parse(expiryDate, DateTimeFormatter.ISO_LOCAL_DATE);
            long days = ChronoUnit.DAYS.between(today, exp);
            return !exp.isBefore(today) && days <= 7;
        } catch (Exception e) {
            return false;
        }
    }
}
