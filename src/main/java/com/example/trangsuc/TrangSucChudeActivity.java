package com.example.trangsuc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.TrangSucAdapter;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.databinding.ActivityTrangsucChudeBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TrangSucChudeActivity extends AppCompatActivity {
    ActivityTrangsucChudeBinding trangsucChudebinding;
    ArrayList<SANPHAM> trangsuccdArrayList = new ArrayList<>();
    TrangSucAdapter trangsuccdAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        trangsucChudebinding = ActivityTrangsucChudeBinding.inflate(getLayoutInflater());
        setContentView(trangsucChudebinding.getRoot());

        Intent intent = getIntent();
        String maNhom = intent.getStringExtra("NHOMSANPHAM"); // ✅ Đổi key đúng
        loadTrangSucChude(maNhom);
    }

    private void loadTrangSucChude(final String maNhom) {
        trangsuccdAdapter = new TrangSucAdapter(this, trangsuccdArrayList);
        trangsucChudebinding.rvtrangsuctheochude.setAdapter(trangsuccdAdapter);
        trangsucChudebinding.rvtrangsuctheochude.setLayoutManager(new GridLayoutManager(getApplicationContext(), 2));

        Response.Listener<String> thanhcong = response -> {
            trangsuccdArrayList.clear();
            Log.d("API_RESPONSE", response); // ✅ Log để debug

            if (response != null && !response.trim().isEmpty()) {
                try {
                    JSONArray jsonArray = new JSONArray(response);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject row_sp = jsonArray.getJSONObject(i);
                        SANPHAM sp = new SANPHAM();
                        sp.masp = row_sp.getString("MaSP");
                        sp.tensp = row_sp.getString("TenSP");
                        sp.dongia = row_sp.getInt("DonGia");
                        sp.mota = row_sp.getString("MoTa");
                        sp.soluonghang = row_sp.getInt("SoLuongHang");
                        sp.hinhanh = row_sp.getString("Hinhanh");
                        sp.manhom = row_sp.getString("MaNhom");
                        sp.ngaycapnhat = row_sp.getString("Ngaycapnhat");
                        sp.hinhchitiet = row_sp.getString("HinhChiTiet");
                        trangsuccdArrayList.add(sp);
                    }
                    trangsuccdAdapter.notifyDataSetChanged();

                    if (trangsuccdArrayList.isEmpty()) {
                        Toast.makeText(getApplicationContext(), "Không có sản phẩm.", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(getApplicationContext(), "Lỗi dữ liệu!", Toast.LENGTH_SHORT).show();
                }
            }
        };

        Response.ErrorListener thatbai = error -> {
            Toast.makeText(getApplicationContext(), "Lỗi mạng: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getTrangsuc, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("manhom", maNhom);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}
