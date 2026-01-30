package com.example.trangsuc.MODEL;

import java.io.Serializable;

public class DANHGIA implements Serializable {
    public int madanhgia;
    public String MaSP;
    public String sdt;
    public float diem;
    public String binhluan;
    public String ngaydanhgia;

    public DANHGIA() {
    }

    public DANHGIA(int madanhgia, String MaSP, String sdt, float diem, String binhluan, String ngaydanhgia) {
        this.madanhgia = madanhgia;
        this.MaSP = MaSP;
        this.sdt = sdt;
        this.diem = diem;
        this.binhluan = binhluan;
        this.ngaydanhgia = ngaydanhgia;
    }
}
