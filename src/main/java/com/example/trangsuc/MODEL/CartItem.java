package com.example.trangsuc.MODEL;

public class CartItem {
    private SANPHAM sanpham;
    private int quantity;

    public CartItem(SANPHAM sanpham, int quantity) {
        this.sanpham = sanpham;
        this.quantity = quantity;
    }

    // Getters
    public SANPHAM getSanpham() {
        return sanpham;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setSanpham(SANPHAM sanpham) {
        this.sanpham = sanpham;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
