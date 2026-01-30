package com.example.trangsuc;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.TrangSucAdapter;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.databinding.ActivitySearchBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private TrangSucAdapter trangSucAdapter;
    private ArrayList<SANPHAM> searchResults = new ArrayList<>();
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestQueue = Volley.newRequestQueue(this);

        // --- Cài đặt Toolbar ---
        setSupportActionBar(binding.toolbarSearch);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // --- Nhận từ khóa tìm kiếm ---
        String keyword = getIntent().getStringExtra("SEARCH_KEYWORD");
        if (keyword == null || keyword.isEmpty()) {
            Toast.makeText(this, "Không có từ khóa tìm kiếm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        getSupportActionBar().setTitle("Kết quả cho: '" + keyword + "'");

        // --- Cài đặt RecyclerView ---
        setupRecyclerView();

        // --- Thực hiện tìm kiếm ---
        performSearch(keyword);
    }

    private void setupRecyclerView() {
        binding.rvSearchResults.setLayoutManager(new GridLayoutManager(this, 2));
        trangSucAdapter = new TrangSucAdapter(this, searchResults);
        binding.rvSearchResults.setAdapter(trangSucAdapter);
    }

    private void performSearch(final String keyword) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_search, // Giả sử bạn đã có url_search trong SERVER.java
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);

                        if (jsonArray.length() == 0) {
                            // Không tìm thấy kết quả
                            binding.rvSearchResults.setVisibility(View.GONE);
                            binding.layoutEmptySearch.setVisibility(View.VISIBLE);
                        } else {
                            // Tìm thấy kết quả
                            binding.rvSearchResults.setVisibility(View.VISIBLE);
                            binding.layoutEmptySearch.setVisibility(View.GONE);

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                SANPHAM sp = new SANPHAM();
                                sp.masp = obj.getString("MaSP");
                                sp.tensp = obj.getString("TenSP");
                                sp.dongia = obj.getInt("DonGia");
                                sp.mota = obj.getString("MoTa");
                                sp.soluonghang = obj.getInt("SoLuongHang");
                                sp.hinhanh = obj.getString("Hinhanh");
                                sp.manhom = obj.getString("MaNhom");
                                searchResults.add(sp);
                            }
                            trangSucAdapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Lỗi phân tích dữ liệu", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Lỗi kết nối: " + error.toString(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("keyword", keyword);
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }

    // Xử lý nút back trên toolbar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
