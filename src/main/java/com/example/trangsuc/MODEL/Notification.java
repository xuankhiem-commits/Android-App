package com.example.trangsuc.MODEL;

public class Notification {
    // === ĐỊNH NGHĨA CÁC LOẠI THÔNG BÁO ===
    public static final String TYPE_CART = "cart";
    public static final String TYPE_FAVORITE = "favorite";
    public static final String TYPE_ORDER = "order"; // Thêm loại thông báo cho đơn hàng

    private String message;
    private long timestamp;
    private String type;

    // Constructor
    public Notification(String message, long timestamp, String type) {
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
    }

    // Getters
    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getType() {
        return type;
    }
}
