package com.example.trangsuc.FRAGMENT;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.NhomSPAdapter;
import com.example.trangsuc.ADAPTER.NhomSPAdapter;
import com.example.trangsuc.ADAPTER.TrangSucAdapter;
import com.example.trangsuc.MODEL.NHOMSANPHAM;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.databinding.FragmentHomeLayoutBinding;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HomeFragment extends Fragment {

    FragmentHomeLayoutBinding homeBinding;

    ArrayList<NHOMSANPHAM> nhomsanphamArrayList = new ArrayList<>();
    ArrayList<SANPHAM> trangsucmoiArrayList = new ArrayList<>();
    ArrayList<SANPHAM> trangsucbanchayArrayList = new ArrayList<>();
    ArrayList<SANPHAM> giatangdanArrayList = new ArrayList<>();

    RequestQueue requestQueue;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        homeBinding = FragmentHomeLayoutBinding.inflate(inflater, container, false);
        return homeBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requestQueue = Volley.newRequestQueue(getContext());
        requestQueue = Volley.newRequestQueue(requireContext());
        loadnhomsanpham();
        loadtrangsucbanchay();
        loadtrangsucmoi();
        loadTrangSucGiaTangDan();
        loadViewFlipper();

    }


    private void loadTrangSucGiaTangDan() {
        TrangSucAdapter giatangdanAdapter = new TrangSucAdapter(getContext(), giatangdanArrayList);
        homeBinding.rvGiaTangDan.setAdapter(giatangdanAdapter);
        homeBinding.rvGiaTangDan.setLayoutManager(new GridLayoutManager(getContext(), 2));
        Response.Listener<String> thanhcong = response -> {
            if (response.length() > 0) {
                try {
                    giatangdanArrayList.clear();
                    JSONArray jsonArray = new JSONArray(response);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        SANPHAM sp = new SANPHAM();
                        JSONObject row_sp = jsonArray.getJSONObject(i);
                        sp.masp = row_sp.getString("MaSP");
                        sp.tensp = row_sp.getString("TenSP");
                        sp.dongia = row_sp.getInt("DonGia");
                        sp.mota = row_sp.getString("MoTa");
                        sp.soluonghang = row_sp.getInt("SoLuongHang");
                        sp.hinhanh = row_sp.getString("Hinhanh");
                        sp.manhom = row_sp.getString("MaNhom");
                        sp.ngaycapnhat = row_sp.getString("Ngaycapnhat");
                        sp.hinhchitiet = row_sp.getString("HinhChiTiet");
                        giatangdanArrayList.add(sp);
                    }
                    giatangdanAdapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    Log.e("LOAD_GIA_TANG_DAN", e.getMessage());
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getContext(),"Thatbai:"+error.getMessage(),Toast.LENGTH_SHORT);
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getTrangsuc, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("trangsucgi", "giatangdan");
                thamso.put("manhom", "");
                return thamso;
            }
        };
        requestQueue.add(stringRequest);
    }




    private void loadViewFlipper() {


        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                if (response.length()>0){
                   for (int i= 0; i<response.length();i++){
                       try {
                           JSONObject row_qc = response.getJSONObject(i);
                           ImageView imageView = new ImageView(getContext());
                           Picasso.get().load(SERVER.server_quangcao + row_qc .getString("hinhquangcao")).into(imageView);
                           imageView.setScaleType(ImageView.ScaleType.FIT_XY);
                           homeBinding.viewflipper.addView(imageView);

                       } catch (JSONException e) {
                           throw new RuntimeException(e);
                       }
                   }
                   homeBinding.viewflipper.setFlipInterval(2000);//time slide 2 giây
                    homeBinding.viewflipper.startFlipping();
                    //homeBinding.viewflipper.setAutoStart(true);
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError e) {
                Toast.makeText(getContext(), "không được phép joson"+e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("LAYQC", e.getMessage());
            }
        };
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(SERVER.url_getqc,thanhcong,thatbai);
        requestQueue.add(jsonArrayRequest);
    }

    private void loadtrangsucmoi() {
        TrangSucAdapter trangsucmoiAdapter = new TrangSucAdapter(getContext(), trangsucmoiArrayList);
        homeBinding.rvTrangsucmoi.setAdapter(trangsucmoiAdapter);
        homeBinding.rvTrangsucmoi.setLayoutManager(new GridLayoutManager(getContext(), 2));

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.length() > 0) {
                    try {
                        trangsucmoiArrayList.clear();
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SANPHAM sp = new SANPHAM();
                            JSONObject row_sp = jsonArray.getJSONObject(i);
                            sp.masp = row_sp.getString("MaSP");
                            sp.tensp = row_sp.getString("TenSP");
                            sp.dongia = row_sp.getInt("DonGia");
                            sp.mota = row_sp.getString("MoTa");
                            sp.soluonghang = row_sp.getInt("SoLuongHang");
                            sp.hinhanh = row_sp.getString("Hinhanh");
                            sp.manhom = row_sp.getString("MaNhom");
                            sp.ngaycapnhat = row_sp.getString("Ngaycapnhat");
                            sp.hinhchitiet = row_sp.getString("HinhChiTiet");
                            trangsucmoiArrayList.add(sp);
                        }
                        trangsucmoiAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "không được phép joson"+e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e("LAYSACHMOI", e.getMessage());
                    }
                }

            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getContext(),"Thatbai:"+error.getMessage(),Toast.LENGTH_SHORT);
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getTrangsuc, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("trangsucgi", "trangsucmoi");
                thamso.put("manhom", "");
                return thamso;
            }
        };
        requestQueue.add(stringRequest);
    }


    private void loadtrangsucbanchay() {

        TrangSucAdapter trangsucbanchayAdapter = new TrangSucAdapter(getContext(), trangsucbanchayArrayList);
        homeBinding.rvTrangsucbanchay.setAdapter(trangsucbanchayAdapter);
        homeBinding.rvTrangsucbanchay.setLayoutManager(new GridLayoutManager(getContext(), 2));
        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.length() > 0) {
                    try {
                        trangsucbanchayArrayList.clear();
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SANPHAM sp = new SANPHAM();
                            JSONObject row_sp = jsonArray.getJSONObject(i);
                            sp.masp = row_sp.getString("MaSP");
                            sp.tensp = row_sp.getString("TenSP");
                            sp.dongia = row_sp.getInt("DonGia");
                            sp.mota = row_sp.getString("MoTa");
                            sp.soluonghang = row_sp.getInt("SoLuongHang");
                            sp.hinhanh = row_sp.getString("Hinhanh");
                            sp.manhom = row_sp.getString("MaNhom");
                            sp.ngaycapnhat = row_sp.getString("Ngaycapnhat");
                            sp.hinhchitiet = row_sp.getString("HinhChiTiet");
                            trangsucbanchayArrayList.add(sp);
                        }
                        trangsucbanchayAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "không được phép joson"+e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e("LAYSACHBANCHAY", e.getMessage());
                    }
                }

            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
//                Log.e("laysachmoi", error.getMessage());
                Toast.makeText(getContext(),"Thatbai:"+error.getMessage(),Toast.LENGTH_SHORT);
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getTrangsuc, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("trangsucgi", "trangsucbanchay");
                thamso.put("manhom", "");
                return thamso;
            }
        };
        requestQueue.add(stringRequest);
    }

    private void loadnhomsanpham() {
        NhomSPAdapter nhomSPAdapter = new NhomSPAdapter(getContext(), nhomsanphamArrayList);
        homeBinding.rvChudetrangsuc.setAdapter(nhomSPAdapter);
        homeBinding.rvChudetrangsuc.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//        nạp dữ liệu từ server về
        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                if (response.length() > 0) {
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject row_cd = response.getJSONObject(i);
                            NHOMSANPHAM nhomsanpham = new NHOMSANPHAM();
                            nhomsanpham.manhom = row_cd.getString("MaNhom");
                            nhomsanpham.tennhom = row_cd.getString("TenNhom");
                            nhomsanpham.hinhnhom = row_cd.getString("HinhNhom");
                            nhomsanphamArrayList.add(nhomsanpham);
                        } catch (JSONException e) {
                            Toast.makeText(getContext(), "Khong doc duoc jsonobject", Toast.LENGTH_SHORT);
                        }
                    }
                    nhomSPAdapter.notifyDataSetChanged();
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("laychude", error.getMessage());
                Toast.makeText(getContext(), "Thatbai:" + error.getMessage(), Toast.LENGTH_SHORT);
            }
        };
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(SERVER.url_getNhom, thanhcong, thatbai);
        requestQueue.add(jsonArrayRequest);
    }

}
