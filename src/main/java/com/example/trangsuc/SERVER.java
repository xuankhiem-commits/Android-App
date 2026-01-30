package com.example.trangsuc;

import com.example.trangsuc.MODEL.USER;

public class SERVER {
    public static String server_add = "http://192.168.38.102/webtrangsuc/";
    public static String server_img = server_add + "hinhanh/";
    public static String server_quangcao = server_add + "quangcao/";
    public static String url_getNhom = server_add + "getNhom.php";
    public static String url_getTrangsuc = server_add + "getTrangsuc.php";
    public static String url_getFavorites = server_add + "getFavorites.php";
    public static String url_getqc = server_add + "getQC.php";
    public static String url_getkh = server_add + "getKH.php";
    public static String url_createKH = server_add + "createKH.php";
    public static String url_search = server_add + "search.php";
    public static String url_getkh_by_sdt = server_add + "getkh_by_sdt.php";
    public static String url_createOrder = server_add + "createOrder.php";
    public static String url_getOrderDetail = server_add + "getOrderDetail.php";
    public static String url_getOrderHistory = server_add + "getOrderHistory.php";
    public static String url_getDanhGia = server_add + "getDanhGia.php";
    public static String url_add_danhgia = server_add + "add_danhgia.php";
    public static int itemTotal = 0;
    public static USER user = null;
}
