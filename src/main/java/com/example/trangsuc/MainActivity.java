package com.example.trangsuc;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.ADAPTER.ViewPager2MainAdapter;
import com.example.trangsuc.FRAGMENT.AccountFragment;
import com.example.trangsuc.FRAGMENT.CartFragment;
import com.example.trangsuc.FRAGMENT.FavoriteFragment;
import com.example.trangsuc.FRAGMENT.HomeFragment;
import com.example.trangsuc.FRAGMENT.NotificationFragment;
import com.example.trangsuc.MODEL.USER;
import com.example.trangsuc.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    ActivityMainBinding mainBinding;
    ArrayList<Fragment> arrFragment = new ArrayList<>();
    ViewPager2MainAdapter viewPager2MainAdapter;
    private static final int CALL_PHONE_PERMISSION_CODE = 1;
    private static final String STORE_PHONE_NUMBER = "0367198797";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SERVER.user == null) {
            restoreUserSession();
        } else {
            initializeUI();
        }
    }

    private void restoreUserSession() {
        SharedPreferences sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userSdt = sessionPrefs.getString("sdt", null);
        if (userSdt == null) {
            goToLoginActivity();
        } else {
            fetchUserDetails(userSdt);
        }
    }

    private void fetchUserDetails(String sdt) {
        // THÊM "MÁY DÒ LỖI" 1: Kiểm tra xem URL có tồn tại không
        if (SERVER.url_getkh_by_sdt == null || SERVER.url_getkh_by_sdt.isEmpty()){
            Toast.makeText(this, "Lỗi nghiêm trọng: URL lấy thông tin người dùng không được định nghĩa!", Toast.LENGTH_LONG).show();
            goToLoginActivity();
            return;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getkh_by_sdt,
                response -> {
                    try {
                        JSONObject userObject = new JSONObject(response);
                        if(userObject.getString("sdt").equals(sdt)){
                            USER user = new USER();
                            user.sdt = userObject.getString("sdt");
                            user.tenkh = userObject.getString("TenKH");
                            user.email = userObject.getString("Email");
                            user.diachi = userObject.getString("DiaChi");
                            user.password = "";
                            SERVER.user = user;
                            initializeUI();
                        } else {
                             // THÊM "MÁY DÒ LỖI" 2: Server trả về dữ liệu không mong muốn
                            Toast.makeText(this, "Khôi phục thất bại. Server trả về: " + response, Toast.LENGTH_LONG).show();
                            goToLoginActivity();
                        }
                    } catch (JSONException e) {
                        // THÊM "MÁY DÒ LỖI" 3: Server trả về chuỗi không phải JSON
                        Toast.makeText(this, "Lỗi phân tích khi khôi phục. Server trả về: " + response, Toast.LENGTH_LONG).show();
                        goToLoginActivity();
                    }
                },
                error -> {
                    // THÊM "MÁY DÒ LỖI" 4: Lỗi kết nối mạng
                    Toast.makeText(this, "Lỗi kết nối khi khôi phục: " + error.toString(), Toast.LENGTH_LONG).show();
                    goToLoginActivity();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("sdt", sdt);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void initializeUI() {
        mainBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mainBinding.getRoot());

        setSupportActionBar(mainBinding.appToolbar);
        ActionBarDrawerToggle actionBarDrawerToggle = new ActionBarDrawerToggle(
                this, mainBinding.drawerlayout, mainBinding.appToolbar, R.string.drawer_open, R.string.drawer_close);
        mainBinding.drawerlayout.addDrawerListener(actionBarDrawerToggle);
        actionBarDrawerToggle.syncState();
        mainBinding.appToolbar.setTitle("");

        setupSearchView();
        mainBinding.navigationview.setNavigationItemSelectedListener(this);
        loadViewPager2Main();
        bottomNavigationViewSelected();
    }

    private void setupSearchView() {
        mainBinding.searchview.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (query != null && !query.trim().isEmpty()) {
                    Intent intent = new Intent(MainActivity.this, SearchActivity.class);
                    intent.putExtra("SEARCH_KEYWORD", query.trim());
                    startActivity(intent);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nviLogout) {
            SharedPreferences sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            sessionPrefs.edit().clear().apply();
            getSharedPreferences("Cart", MODE_PRIVATE).edit().clear().apply();
            getSharedPreferences("FavoriteProducts", MODE_PRIVATE).edit().clear().apply();
            SERVER.user = null;
            goToLoginActivity();
        } else if (id == R.id.nviMessenger) {
            openZalo("0906631242");
        } else if (id == R.id.nviphone) {
            openDialer("0906631242");
        } else if (id == R.id.nviMap) {
            openGoogleMap();
        }

        mainBinding.drawerlayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // --- Các hàm còn lại giữ nguyên ---

    private void bottomNavigationViewSelected() {
        mainBinding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemid = item.getItemId();
            if (itemid == R.id.mnCart) mainBinding.viewpager2.setCurrentItem(0);
            else if (itemid == R.id.mnFavorite) mainBinding.viewpager2.setCurrentItem(1);
            else if (itemid == R.id.mnHome) mainBinding.viewpager2.setCurrentItem(2);
            else if (itemid == R.id.mnnotifications) mainBinding.viewpager2.setCurrentItem(3);
            else if (itemid == R.id.mnaccount) mainBinding.viewpager2.setCurrentItem(4);
            return true;
        });
    }

    public void loadViewPager2Main() {
        arrFragment.clear();
        arrFragment.add(new CartFragment());
        arrFragment.add(new FavoriteFragment());
        arrFragment.add(new HomeFragment());
        arrFragment.add(new NotificationFragment());
        arrFragment.add(new AccountFragment());
        viewPager2MainAdapter = new ViewPager2MainAdapter(getSupportFragmentManager(), getLifecycle(), arrFragment);
        mainBinding.viewpager2.setAdapter(viewPager2MainAdapter);
        mainBinding.viewpager2.setCurrentItem(2);
        mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnHome);
        mainBinding.viewpager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 0) mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnCart);
                else if (position == 1) mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnFavorite);
                else if (position == 2) mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnHome);
                else if (position == 3) mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnnotifications);
                else if (position == 4) mainBinding.bottomNavigationView.setSelectedItemId(R.id.mnaccount);
            }
        });
    }

    private void openZalo(String number) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://zalo.me/" + number));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Không tìm thấy ứng dụng Zalo!", Toast.LENGTH_SHORT).show();
        }
    }

    private void openDialer(String number) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            makePhoneCall(number);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, CALL_PHONE_PERMISSION_CODE);
        }
    }

    private void makePhoneCall(String number) {
        Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number));
        if (callIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(callIntent);
        } else {
            showToast("Thiết bị không hỗ trợ chức năng gọi điện");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CALL_PHONE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall(STORE_PHONE_NUMBER);
            } else {
                showToast("Bạn đã từ chối cấp quyền gọi điện");
            }
        }
    }

    private void showToast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void openGoogleMap() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.app.goo.gl/hJL56kqqtwNn3VXs6"));
        startActivity(intent);
    }
}
