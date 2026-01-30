package com.example.trangsuc;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.OrderHistoryAdapter;
import com.example.trangsuc.MODEL.OrderHistory;
import com.example.trangsuc.databinding.ActivityOrderHistoryBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class OrderHistoryActivity extends AppCompatActivity {

    private ActivityOrderHistoryBinding binding;
    private OrderHistoryAdapter adapter;
    private ArrayList<OrderHistory> orderHistoryList = new ArrayList<>();
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestQueue = Volley.newRequestQueue(this);

        setSupportActionBar(binding.toolbarOrderHistory);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        setupRecyclerView();
        fetchOrderHistory();
    }

    private void setupRecyclerView() {
        binding.rvOrderHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(this, orderHistoryList);
        binding.rvOrderHistory.setAdapter(adapter);
    }

    private void fetchOrderHistory() {
        if (SERVER.user == null || SERVER.user.sdt == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để xem lịch sử", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // === THÊM HÀNG RÀO BẢO VỆ ===
        if (SERVER.url_getOrderHistory == null || SERVER.url_getOrderHistory.isEmpty()) {
            Toast.makeText(this, "Lỗi: Đường dẫn API lịch sử không được định nghĩa.", Toast.LENGTH_LONG).show();
            binding.rvOrderHistory.setVisibility(View.GONE);
            binding.layoutEmptyOrder.setVisibility(View.VISIBLE);
            return;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getOrderHistory,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        if (jsonArray.length() == 0) {
                            binding.rvOrderHistory.setVisibility(View.GONE);
                            binding.layoutEmptyOrder.setVisibility(View.VISIBLE);
                        } else {
                            binding.rvOrderHistory.setVisibility(View.VISIBLE);
                            binding.layoutEmptyOrder.setVisibility(View.GONE);

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                OrderHistory order = new OrderHistory();
                                order.maHD = obj.getInt("MaHD");
                                order.ngayLapHD = obj.getString("NgayLapHD");
                                order.tongTien = obj.getDouble("TongTien");
                                orderHistoryList.add(order);
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } catch (JSONException e) {
                        String errorMessage = "Lỗi phân tích JSON. Server trả về:\n" + response;
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                        binding.rvOrderHistory.setVisibility(View.GONE);
                        binding.layoutEmptyOrder.setVisibility(View.VISIBLE);
                    }
                },
                error -> Toast.makeText(this, "Lỗi kết nối: " + error.toString(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("sdt", SERVER.user.sdt);
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
