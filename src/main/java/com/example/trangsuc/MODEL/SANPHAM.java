package com.example.trangsuc.MODEL;

import java.io.Serializable;

public class SANPHAM implements Serializable {
    public String masp, tensp;
    public int dongia;
    public String mota;
    public int soluonghang;
    public String hinhanh, manhom, ngaycapnhat;
    public String hinhchitiet;

    public SANPHAM(String masp, String tensp, int dongia, String mota, int soluonghang, String hinhanh, String manhom, String ngaycapnhat, String hinhchitiet) {
        this.masp = masp;
        this.tensp = tensp;
        this.dongia = dongia;
        this.mota = mota;
        this.soluonghang = soluonghang;
        this.hinhanh = hinhanh;
        this.manhom = manhom;
        this.ngaycapnhat = ngaycapnhat;
        this.hinhchitiet = hinhchitiet;
    }

    public SANPHAM() {
    }
}
