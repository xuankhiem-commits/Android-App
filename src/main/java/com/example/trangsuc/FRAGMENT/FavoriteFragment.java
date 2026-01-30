package com.example.trangsuc.FRAGMENT;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.TrangSucAdapter;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.databinding.FragmentFavoriteLayoutBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class FavoriteFragment extends Fragment {

    private FragmentFavoriteLayoutBinding binding;
    private ArrayList<SANPHAM> favoriteList = new ArrayList<>();
    private TrangSucAdapter favoriteAdapter;
    private RequestQueue requestQueue;

    private final String PREF_NAME = "FavoriteProducts";
    private final String KEY_FAVORITES = "FavoriteIDs";

    // === BỘ LẮNG NGHE SỰ THAY ĐỔI ===
    private final BroadcastReceiver favoriteChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // Khi nghe thấy tin nhắn "tym" thay đổi, tải lại danh sách yêu thích
            loadFavoriteProducts();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoriteLayoutBinding.inflate(inflater, container, false);
        // Đăng ký bộ lắng nghe tin nhắn
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(favoriteChangeReceiver, new IntentFilter(TrangSucAdapter.ACTION_FAVORITE_CHANGED));
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requestQueue = Volley.newRequestQueue(requireContext());
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        binding.rvFavorite.setLayoutManager(new GridLayoutManager(getContext(), 2));
        favoriteAdapter = new TrangSucAdapter(getContext(), favoriteList);
        binding.rvFavorite.setAdapter(favoriteAdapter);
        // << ĐÃ XÓA LISTENER CŨ GÂY LỖI >>
    }

    private void loadFavoriteProducts() {
        if (getContext() == null) return;

        SharedPreferences sp = getContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> favoriteIds = sp.getStringSet(KEY_FAVORITES, new HashSet<>());

        if (favoriteIds.isEmpty()) {
            favoriteList.clear();
            favoriteAdapter.notifyDataSetChanged();
            // Hiển thị giao diện trống
            binding.rvFavorite.setVisibility(View.GONE);
            binding.tvFavoriteTitle.setVisibility(View.VISIBLE);
            return;
        } else {
            binding.rvFavorite.setVisibility(View.VISIBLE);
            binding.tvFavoriteTitle.setVisibility(View.GONE);
        }

        String idsJson = new JSONArray(favoriteIds).toString();

        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_getFavorites,
                response -> {
                    favoriteList.clear();
                    try {
                        JSONArray arr = new JSONArray(response);
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            SANPHAM spObj = new SANPHAM();
                            spObj.masp = o.getString("MaSP");
                            spObj.tensp = o.getString("TenSP");
                            spObj.dongia = o.getInt("DonGia");
                            spObj.mota = o.getString("MoTa");
                            spObj.soluonghang = o.getInt("SoLuongHang");
                            spObj.hinhanh = o.getString("Hinhanh");
                            spObj.manhom = o.getString("MaNhom");
                            spObj.ngaycapnhat = o.getString("Ngaycapnhat");
                            spObj.hinhchitiet = o.getString("HinhChiTiet");
                            favoriteList.add(spObj);
                        }
                        favoriteAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e("FavoriteFragment", "JSON Error: " + e.getMessage());
                    }
                },
                error -> Log.e("FavoriteFragment", "Volley Error: " + error.toString())
        ) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("favorite_ids", idsJson);
                return params;
            }
        };

        requestQueue.add(request);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại dữ liệu mỗi khi quay lại màn hình này
        loadFavoriteProducts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Hủy đăng ký tất cả các bộ lắng nghe để tránh rò rỉ bộ nhớ
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(favoriteChangeReceiver);
        if (favoriteAdapter != null) {
            favoriteAdapter.unregisterReceiver();
        }
        binding = null;
    }
}
