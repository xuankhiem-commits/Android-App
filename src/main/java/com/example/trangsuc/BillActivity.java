package com.example.trangsuc;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.BillProductAdapter;
import com.example.trangsuc.MODEL.BillProduct;
import com.example.trangsuc.databinding.ActivityBillBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BillActivity extends AppCompatActivity {

    private ActivityBillBinding binding;
    private BillProductAdapter productAdapter;
    private ArrayList<BillProduct> productList = new ArrayList<>();
    private RequestQueue requestQueue;
    private int currentOrderId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBillBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestQueue = Volley.newRequestQueue(this);

        setSupportActionBar(binding.toolbarBill);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        currentOrderId = getIntent().getIntExtra("ORDER_ID", -1);
        if (currentOrderId == -1) {
            Toast.makeText(this, "Mã hóa đơn không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupRecyclerView();
        fetchBillDetails(currentOrderId);

        binding.btnSubmitOrderReview.setOnClickListener(view -> {
            float rating = binding.rbOrderRating.getRating();
            String comment = binding.edtOrderComment.getText().toString().trim();
            
            if (productList.isEmpty()) {
                Toast.makeText(this, "Không có sản phẩm để đánh giá", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Gửi đánh giá cho các sản phẩm trong đơn hàng
            submitOrderReview(rating, comment);
        });
    }

    private void submitOrderReview(float rating, String comment) {
        // Đánh giá cho tất cả sản phẩm trong đơn hàng
        for (BillProduct product : productList) {
            sendReviewRequest(product.MaSP, rating, comment);
        }

        Toast.makeText(this, "Cảm ơn bạn đã đánh giá các sản phẩm!", Toast.LENGTH_LONG).show();
        binding.btnSubmitOrderReview.setEnabled(false);
        binding.btnSubmitOrderReview.setText("Đã Đánh Giá");
    }

    private void sendReviewRequest(String MaSP, float rating, String comment) {
        StringRequest request = new StringRequest(
                Request.Method.POST,
                SERVER.url_add_danhgia,
                response -> {
                },
                error -> {}
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("MaSP", MaSP); // Sử dụng MaSP thực tế thay vì "order"
                params.put("sdt", SERVER.user.sdt);
                params.put("diem", String.valueOf(rating));
                params.put("binhluan", comment);
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void setupRecyclerView() {
        binding.rvBillProducts.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new BillProductAdapter(this, productList);
        binding.rvBillProducts.setAdapter(productAdapter);
    }

    private void fetchBillDetails(final int orderId) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getOrderDetail,
                response -> {
                    try {
                        JSONObject res = new JSONObject(response);
                        if (res.getString("status").equals("success")) {
                            JSONObject orderDetails = res.getJSONObject("order_details");
                            JSONArray productArray = res.getJSONArray("product_list");

                            binding.tvBillId.setText("Mã HĐ: #" + orderDetails.getString("MaHD"));
                            binding.tvBillCustomerName.setText(orderDetails.getString("TenKH"));
                            binding.tvBillSdt.setText("SĐT: " + orderDetails.getString("sdt"));
                            binding.tvBillAddress.setText("Địa chỉ: " + orderDetails.getString("DiaChi"));
                            binding.tvBillTotalPrice.setText(NumberFormat.getInstance().format(orderDetails.getDouble("TongTien")) + " đ");
                            binding.tvBillDate.setText(formatDate(orderDetails.getString("NgayLapHD")));

                            productList.clear();
                            for (int i = 0; i < productArray.length(); i++) {
                                JSONObject productObj = productArray.getJSONObject(i);
                                BillProduct product = new BillProduct();
                                // QUAN TRỌNG: Lấy đúng MaSP từ server
                                product.MaSP = productObj.getString("MaSP");
                                product.tenSP = productObj.getString("TenSP");
                                product.hinhAnh = productObj.getString("Hinhanh");
                                product.soLuong = productObj.getInt("SoLuong");
                                product.donGia = productObj.getDouble("DonGia");
                                productList.add(product);
                            }
                            productAdapter.notifyDataSetChanged();

                        } else {
                            Toast.makeText(this, res.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Lỗi dữ liệu", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Lỗi kết nối", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("order_id", String.valueOf(orderId));
                return params;
            }
        };
        requestQueue.add(stringRequest);
    }

    private String formatDate(String dateString) {
        try {
            SimpleDateFormat fromServer = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat toUser = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault());
            Date date = fromServer.parse(dateString);
            return date != null ? toUser.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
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
