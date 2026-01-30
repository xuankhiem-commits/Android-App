package com.example.trangsuc;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.databinding.ActivityRegisterBinding;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    ActivityRegisterBinding registerBinding;
    Intent intent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerBinding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(registerBinding.getRoot());
        intent = getIntent();

        registerBinding.btnRegis.setOnClickListener(v -> Dangky());

        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        Intent intent = o.getData();
                        registerBinding.edtsdt1.setText(intent.getStringExtra("sdt"));
                        registerBinding.edtPassword1.setText(intent.getStringExtra("Password"));
                    }
                }
        );
        registerBinding.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                activityResultLauncher.launch(intent);
            }
        });// Hàm finish() này là đúng
    }


    private void Dangky() {
        // --- Lấy dữ liệu và xóa khoảng trắng thừa ---
        String sdt = registerBinding.edtsdt1.getText().toString().trim();
        String email = registerBinding.edtEmail1.getText().toString().trim();
        String password = registerBinding.edtPassword1.getText().toString().trim();
        String tenkh = registerBinding.edtTenKH1.getText().toString().trim();
        String diachi = registerBinding.edtDiachi1.getText().toString().trim();

        // --- Kiểm tra đầu vào ---
        if (TextUtils.isEmpty(sdt) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(tenkh)) {
            Toast.makeText(this, "Vui lòng nhập đủ các trường bắt buộc", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Tạo yêu cầu gửi lên server ---
        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_createKH,
                response -> {
                    String trimmedResponse = response.trim();

                    if (trimmedResponse.equalsIgnoreCase("success")) {
                        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

                        // Tạo Intent MỚI để trả kết quả về màn hình Login
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("sdt", sdt);
                        resultIntent.putExtra("password", password);
                        setResult(RESULT_OK, resultIntent);
                        finish(); // Đóng màn hình đăng ký

                    } else if (trimmedResponse.equalsIgnoreCase("exists")) {
                        Toast.makeText(this, "SĐT hoặc Email này đã tồn tại!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Đăng ký thất bại, vui lòng thử lại.", Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Lỗi kết nối: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                // SỬA LỖI: Gửi đi với key viết thường để khớp với server PHP
                params.put("sdt", sdt);
                params.put("email", email);
                params.put("password", password);
                params.put("tenkh", tenkh);
                params.put("diachi", diachi);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(stringRequest);
    }
}
