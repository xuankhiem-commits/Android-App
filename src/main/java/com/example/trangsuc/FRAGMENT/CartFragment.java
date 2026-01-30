package com.example.trangsuc.FRAGMENT;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.CartAdapter;
import com.example.trangsuc.MODEL.CartItem;
import com.example.trangsuc.MODEL.Notification;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.databinding.FragmentCartLayoutBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CartFragment extends Fragment {

    private FragmentCartLayoutBinding binding;
    private ArrayList<CartItem> cartList = new ArrayList<>();
    private CartAdapter cartAdapter;
    private RequestQueue requestQueue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requestQueue = Volley.newRequestQueue(requireContext());
        setupRecyclerView();

        // === BẮT SỰ KIỆN CHO NÚT THANH TOÁN ===
        binding.btnCheckout.setOnClickListener(v -> handleCheckout());
    }

    private void handleCheckout() {
        if (SERVER.user == null) {
            Toast.makeText(getContext(), "Vui lòng đăng nhập để thanh toán", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartList.isEmpty()) {
            Toast.makeText(getContext(), "Giỏ hàng của bạn đang trống", Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển đổi giỏ hàng thành chuỗi JSON để gửi đi
        JSONObject cartJsonForServer = new JSONObject();
        for (CartItem item : cartList) {
            try {
                cartJsonForServer.put(item.getSanpham().masp, item.getQuantity());
            } catch (JSONException e) {
                // Bỏ qua nếu có lỗi
            }
        }

        // Gửi yêu cầu đặt hàng lên server
        StringRequest checkoutRequest = new StringRequest(Request.Method.POST, SERVER.url_createOrder, // Giả sử bạn đã có url_createOrder trong SERVER.java
                response -> {
                    try {
                        JSONObject res = new JSONObject(response);
                        if (res.getString("status").equals("success")) {
                            int orderId = res.getInt("order_id");
                            Toast.makeText(getContext(), "Đặt hàng thành công!", Toast.LENGTH_LONG).show();

                            // Tạo thông báo mới
                            String message = "Đơn hàng #" + orderId + " của bạn đã được đặt thành công.";
                            // SỬA LỖI: Dùng đúng loại thông báo cho đơn hàng
                            NotificationFragment.addNotification(new Notification(message, System.currentTimeMillis(), Notification.TYPE_ORDER));

                            // Xóa giỏ hàng
                            clearCart();
                        } else {
                            Toast.makeText(getContext(), "Đặt hàng thất bại: " + res.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "Lỗi phân tích phản hồi từ server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Lỗi kết nối: " + error.toString(), Toast.LENGTH_LONG).show()
        )
        {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("sdt", SERVER.user.sdt);
                params.put("cart_items", cartJsonForServer.toString());
                return params;
            }
        };

        requestQueue.add(checkoutRequest);
    }

    private void clearCart() {
        // Xóa khỏi danh sách hiện tại và cập nhật giao diện
        cartList.clear();
        cartAdapter.notifyDataSetChanged();
        showEmptyCart();

        // Xóa khỏi SharedPreferences
        if (getContext() != null) {
            SharedPreferences sharedPreferences = getContext().getSharedPreferences("Cart", Context.MODE_PRIVATE);
            sharedPreferences.edit().clear().apply();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void setupRecyclerView() {
        binding.rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        cartAdapter = new CartAdapter(getContext(), cartList);
        binding.rvCart.setAdapter(cartAdapter);
        cartAdapter.setOnItemRemovedListener(this::calculateTotalPrice);
    }

    private void loadCart() {
        if (getContext() == null) return;
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("Cart", Context.MODE_PRIVATE);
        String cartJson = sharedPreferences.getString("CartItems", "{}");

        try {
            JSONObject cartObject = new JSONObject(cartJson);
            if (cartObject.length() == 0) {
                showEmptyCart();
                return;
            }
            showCart();

            JSONArray idJsonArray = cartObject.names();
            if (idJsonArray == null) {
                showEmptyCart();
                return;
            }

            StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getFavorites,
                    response -> {
                        cartList.clear();
                        try {
                            JSONArray productsArray = new JSONArray(response);
                            for (int i = 0; i < productsArray.length(); i++) {
                                JSONObject productObject = productsArray.getJSONObject(i);
                                SANPHAM sp = parseSanpham(productObject);
                                int quantity = cartObject.optInt(sp.masp);
                                if (quantity > 0) {
                                    cartList.add(new CartItem(sp, quantity));
                                }
                            }
                            cartAdapter.notifyDataSetChanged();
                            calculateTotalPrice();
                        } catch (JSONException e) {
                            Log.e("CartFragment", "JSON parsing error: " + e.getMessage());
                        }
                    },
                    error -> Log.e("CartFragment", "Volley error: " + error.toString())) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    params.put("favorite_ids", idJsonArray.toString());
                    return params;
                }
            };
            requestQueue.add(stringRequest);

        } catch (JSONException e) {
            Log.e("CartFragment", "Cart loading error: " + e.getMessage());
            showEmptyCart();
        }
    }

    private void calculateTotalPrice() {
        double total = 0;
        for (CartItem item : cartList) {
            total += item.getSanpham().dongia * item.getQuantity();
        }
        binding.tvTotalPrice.setText(NumberFormat.getInstance().format(total) + " đ");

        if (cartList.isEmpty()) {
            showEmptyCart();
        }
    }

    private void showEmptyCart() {
        binding.rvCart.setVisibility(View.GONE);
        binding.bottomBar.setVisibility(View.GONE);
        binding.layoutEmptyCart.setVisibility(View.VISIBLE);
    }

    private void showCart() {
        binding.rvCart.setVisibility(View.VISIBLE);
        binding.bottomBar.setVisibility(View.VISIBLE);
        binding.layoutEmptyCart.setVisibility(View.GONE);
    }

    private SANPHAM parseSanpham(JSONObject jsonObject) throws JSONException {
        SANPHAM sp = new SANPHAM();
        sp.masp = jsonObject.getString("MaSP");
        sp.tensp = jsonObject.getString("TenSP");
        sp.dongia = jsonObject.getInt("DonGia");
        sp.mota = jsonObject.getString("MoTa");
        sp.soluonghang = jsonObject.getInt("SoLuongHang");
        sp.hinhanh = jsonObject.getString("Hinhanh");
        sp.manhom = jsonObject.getString("MaNhom");
        sp.ngaycapnhat = jsonObject.getString("Ngaycapnhat");
        sp.hinhchitiet = jsonObject.getString("HinhChiTiet");
        return sp;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
