package com.example.trangsuc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.DanhGiaAdapter;
import com.example.trangsuc.ADAPTER.SlideImageAdapter;
import com.example.trangsuc.ADAPTER.TrangSucAdapter;
import com.example.trangsuc.FRAGMENT.NotificationFragment;
import com.example.trangsuc.MODEL.DANHGIA;
import com.example.trangsuc.MODEL.HINH;
import com.example.trangsuc.MODEL.Notification;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.databinding.ActivityChitietTrangsucBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TrangSucChitietActivity extends AppCompatActivity implements View.OnClickListener {

    ActivityChitietTrangsucBinding trangsucctbinding;
    SANPHAM trangsuc;

    private ArrayList<DANHGIA> danhgiaArrayList = new ArrayList<>();
    private DanhGiaAdapter danhGiaAdapter;

    private ArrayList<SANPHAM> SPTuongTuList = new ArrayList<>();
    private TrangSucAdapter SPTuongTuAdapter;

    private SharedPreferences favoritePrefs;
    private Set<String> favoriteIds;
    private boolean isFavorite = false;
    private final String PREF_NAME = "FavoriteProducts";
    private final String KEY_FAVORITES = "FavoriteIDs";
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        trangsucctbinding = ActivityChitietTrangsucBinding.inflate(getLayoutInflater());
        setContentView(trangsucctbinding.getRoot());

        requestQueue = Volley.newRequestQueue(this);

        setSupportActionBar(trangsucctbinding.toolbarCT);
        getSupportActionBar().setTitle("");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        trangsuc = (SANPHAM) getIntent().getSerializableExtra("SANPHAM");

        if (trangsuc == null) {
            Toast.makeText(this, "Lỗi: Không thể tải thông tin sản phẩm.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        favoritePrefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        favoriteIds = new HashSet<>(favoritePrefs.getStringSet(KEY_FAVORITES, new HashSet<>()));

        loadTrangsucCT();
        loadSpinnerSoluong();
        loadSlides();

        loadDanhGia(trangsuc.masp);

        loadSanPhamTuongTu(trangsuc.manhom);

        trangsucctbinding.btnThemgiohang.setOnClickListener(this);
        trangsucctbinding.btnMuangay.setOnClickListener(this);
        trangsucctbinding.btnSubmitReview.setOnClickListener(view -> {
            float rating = trangsucctbinding.rbUserRating.getRating();
            String comment = trangsucctbinding.edtReviewComment.getText().toString();
            submitReview(rating, comment);
        });
    }

    private void submitReview(float rating, String comment) {
        if (SERVER.user == null) {
            Toast.makeText(this,
                    "Vui lòng đăng nhập để đánh giá",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                SERVER.url_add_danhgia,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getString("status").equals("success")) {
                            Toast.makeText(this,
                                    "Đánh giá thành công",
                                    Toast.LENGTH_SHORT).show();
                            loadDanhGia(trangsuc.masp);
                        } else {
                            Toast.makeText(this,
                                    json.getString("message"),
                                    Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this,
                                "Server Response: " + response,
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this,
                        "Lỗi gửi đánh giá",
                        Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("MaSP", trangsuc.masp);
                params.put("sdt", SERVER.user.sdt);
                params.put("diem", String.valueOf(rating));
                params.put("binhluan", comment);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void loadDanhGia(String MaSP) {
        danhGiaAdapter = new DanhGiaAdapter(this, danhgiaArrayList);
        trangsucctbinding.rvDanhGia.setLayoutManager(new LinearLayoutManager(this));
        trangsucctbinding.rvDanhGia.setAdapter(danhGiaAdapter);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                SERVER.url_getDanhGia,
                response -> {
                    try {
                        danhgiaArrayList.clear();
                        JSONArray array = new JSONArray(response);

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject row = array.getJSONObject(i);
                            danhgiaArrayList.add(new DANHGIA(
                                    row.getInt("madanhgia"),
                                    row.getString("MaSP"),
                                    row.getString("sdt"),
                                    (float) row.getDouble("diem"),
                                    row.getString("binhluan"),
                                    row.getString("ngaydanhgia")
                            ));
                        }
                        danhGiaAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(this,
                                "Lỗi xử lý dữ liệu đánh giá",
                                Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this,
                        "Lỗi tải đánh giá",
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("MaSP", MaSP);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    private void loadSanPhamTuongTu(String maNhom) {
        trangsucctbinding.rvSanPhamTuongTu.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        SPTuongTuAdapter = new TrangSucAdapter(this, SPTuongTuList);
        trangsucctbinding.rvSanPhamTuongTu.setAdapter(SPTuongTuAdapter);

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.length() > 0) {
                    try {
                        SPTuongTuList.clear();
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject row_sp = jsonArray.getJSONObject(i);
                            String masp = row_sp.getString("MaSP");
                            if (masp.equals(trangsuc.masp)) {
                                continue;
                            }
                            SANPHAM sp = new SANPHAM();
                            sp.masp = masp;
                            sp.tensp = row_sp.getString("TenSP");
                            sp.dongia = row_sp.getInt("DonGia");
                            sp.mota = row_sp.getString("MoTa");
                            sp.soluonghang = row_sp.getInt("SoLuongHang");
                            sp.hinhanh = row_sp.getString("Hinhanh");
                            sp.manhom = row_sp.getString("MaNhom");
                            sp.ngaycapnhat = row_sp.getString("Ngaycapnhat");
                            sp.hinhchitiet = row_sp.getString("HinhChiTiet");
                            SPTuongTuList.add(sp);
                        }
                        SPTuongTuAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e("LAYSANPHAMTT", e.getMessage());
                    }
                }
            }
        };

        Response.ErrorListener thatbai = error -> {};

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getTrangsuc, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("manhom", maNhom);
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.trangsucct_menu, menu);
        updateFavoriteIcon(menu.findItem(R.id.chitietsanpham_menu_favorite));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.chitietsanpham_menu_favorite) {
            toggleFavorite(item);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateFavoriteIcon(MenuItem favoriteItem) {
        if (favoriteItem != null && trangsuc != null) {
            isFavorite = favoriteIds.contains(trangsuc.masp);
            if (isFavorite) {
                favoriteItem.setIcon(R.drawable.outline_bookmark_heart_24);
            } else {
                favoriteItem.setIcon(R.drawable.ic_heart);
            }
        }
    }

    private void toggleFavorite(MenuItem favoriteItem) {
        if (trangsuc == null) return;
        SharedPreferences.Editor editor = favoritePrefs.edit();
        isFavorite = !isFavorite;
        if (isFavorite) {
            favoriteIds.add(trangsuc.masp);
            favoriteItem.setIcon(R.drawable.outline_bookmark_heart_24);
            Toast.makeText(this, "Đã thêm vào Yêu thích", Toast.LENGTH_SHORT).show();
            NotificationFragment.addNotification(new Notification("Đã thêm '" + trangsuc.tensp + "' vào danh sách Yêu thích.", System.currentTimeMillis(), Notification.TYPE_FAVORITE));
        } else {
            favoriteIds.remove(trangsuc.masp);
            favoriteItem.setIcon(R.drawable.ic_heart);
            Toast.makeText(this, "Đã xóa khỏi Yêu thích", Toast.LENGTH_SHORT).show();
        }
        editor.putStringSet(KEY_FAVORITES, favoriteIds);
        editor.apply();
        LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(TrangSucAdapter.ACTION_FAVORITE_CHANGED));
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnThemgiohang) {
            themVaoGioHang(view);
        } else if (view.getId() == R.id.btnMuangay) {
            handleBuyNow();
        }
    }

    private void handleBuyNow() {
        if (SERVER.user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int quantity = Integer.parseInt(trangsucctbinding.spinnerSLmua.getSelectedItem().toString());
            JSONObject miniCart = new JSONObject();
            miniCart.put(trangsuc.masp, quantity);
            StringRequest buyNowRequest = new StringRequest(Request.Method.POST, SERVER.url_createOrder,
                    response -> {
                        try {
                            JSONObject res = new JSONObject(response);
                            if (res.getString("status").equals("success")) {
                                Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show();
                                NotificationFragment.addNotification(new Notification("Đơn hàng nhanh #" + res.getInt("order_id") + " đã được đặt thành công.", System.currentTimeMillis(), Notification.TYPE_ORDER));
                            }
                        } catch (JSONException e) { e.printStackTrace(); }
                    },
                    error -> Toast.makeText(this, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
            ) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("sdt", SERVER.user.sdt);
                    params.put("cart_items", miniCart.toString());
                    return params;
                }
            };
            requestQueue.add(buyNowRequest);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void themVaoGioHang(View view) {
        try {
            int soLuong = Integer.parseInt(trangsucctbinding.spinnerSLmua.getSelectedItem().toString());
            SharedPreferences sharedPreferences = getSharedPreferences("Cart", MODE_PRIVATE);
            String cartJson = sharedPreferences.getString("CartItems", "{}");
            JSONObject cart = new JSONObject(cartJson);
            cart.put(trangsuc.masp, cart.optInt(trangsuc.masp, 0) + soLuong);
            sharedPreferences.edit().putString("CartItems", cart.toString()).apply();
            NotificationFragment.addNotification(new Notification("Đã thêm " + soLuong + " x '" + trangsuc.tensp + "' vào giỏ hàng.", System.currentTimeMillis(), Notification.TYPE_CART));
            Toast.makeText(this, "Thêm vào giỏ hàng thành công!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadSlides() {
        ArrayList<HINH> slideArr = new ArrayList<>();
        slideArr.add(new HINH(trangsuc.hinhanh));
        if (trangsuc.hinhchitiet != null && !trangsuc.hinhchitiet.equals("null")) {
            for (String hinh : trangsuc.hinhchitiet.split(";")) {
                slideArr.add(new HINH(hinh));
            }
        }
        trangsucctbinding.viewpager2Slide.setAdapter(new SlideImageAdapter(this, slideArr));
        trangsucctbinding.circleIndicator3.setViewPager(trangsucctbinding.viewpager2Slide);
    }

    private void loadSpinnerSoluong() {
        ArrayList<String> arrString = new ArrayList<>();
        for (int i = 1; i <= 10; i++) arrString.add(String.valueOf(i));
        trangsucctbinding.spinnerSLmua.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arrString));
    }

    private void loadTrangsucCT() {
        trangsucctbinding.tvTenspct.setText(trangsuc.tensp);
        trangsucctbinding.tvGiaspct.setText(NumberFormat.getInstance().format(trangsuc.dongia));
        trangsucctbinding.tvChudect.setText(trangsuc.manhom);
        trangsucctbinding.tvNgaycapnhatct.setText(trangsuc.ngaycapnhat);
        trangsucctbinding.tvSLbanct.setText(String.valueOf(trangsuc.soluonghang));
        trangsucctbinding.tvMotact.setText(trangsuc.mota);
    }
}
