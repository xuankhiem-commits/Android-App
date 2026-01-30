package com.example.trangsuc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.trangsuc.MODEL.USER;
import com.example.trangsuc.databinding.ActivityLoginBinding;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    ActivityLoginBinding loginBinding;

    SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        loginBinding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(loginBinding.getRoot());
        //
        sharedPreferences = getSharedPreferences("nguoidung4",MODE_PRIVATE);
        //docj tennguoidung vaf matkhau napj leen form
        if(sharedPreferences.getString("sdt",null)==null){
            //nạp lên form
            loginBinding.edtsdt.setText(sharedPreferences.getString("sdt",""));
            loginBinding.etPassword.setText(sharedPreferences.getString("password",""));
        }
        loginBinding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String sdt = loginBinding.edtsdt.getText().toString();
                String password = loginBinding.etPassword.getText().toString();

                if(sdt.length()==0 || password.length()==0){
                    Snackbar.make(view,"đăng nhập thất bại", Snackbar.LENGTH_SHORT).show();
                }else{
                    Response.Listener<String> thanhcong = new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            if (response.trim().equals("errror"))
                                Snackbar.make(view, "Error", Snackbar.LENGTH_SHORT).show();
                            else if(response.equals("fail") )
                                Snackbar.make(view, "Tài khoản hoặc pass ko đúng", Snackbar.LENGTH_SHORT).show();
                            else{
                                try
                                {
                                    USER user = new USER();
                                    JSONObject jsonObject = new JSONObject(response);
                                    user.sdt = sdt;
                                    user.email = jsonObject.getString("Email");
                                    user.password = password;
                                    user.tenkh = jsonObject.getString("TenKH");
                                    user.diachi = jsonObject.getString("DiaChi");

                                    SERVER.user = user;

                                    //lưu thông tin user xuống SharedPreference
                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString("sdt",sdt);
                                    editor.putString("email",user.email);
                                    editor.putString("password",password);
                                    editor.putString("tenkh",user.tenkh);
                                    editor.putString("diachi",user.diachi);
                                    editor.commit();
                                    Snackbar.make(view, "đăng nhập thành công!",Snackbar.LENGTH_SHORT).show();
                                    Intent intent = new Intent(getApplicationContext(),MainActivity.class);
                                    startActivity(intent);

                                }
                                catch (JSONException e)
                                {
                                    Snackbar.make(view, "đăng nhập thất bại" +e.getMessage(),Snackbar.LENGTH_SHORT).show();
                                }
                            }
                        }
                    };
                    Response.ErrorListener thatbai = new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
//                            Log.e("TAG", "Login error: ", error);
                            Snackbar.make(view, "đăng nhập thất bại" +error.getMessage(),Snackbar.LENGTH_LONG).show();
                        }
                    };
                    StringRequest stringRequest = new StringRequest(Request.Method.POST,SERVER.url_getkh, thanhcong , thatbai){
                        @Nullable
                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            HashMap<String, String> thamso = new HashMap<>();
                            thamso.put("sdt",sdt);
                            thamso.put("password",password);
                            return thamso;
                        }
                    };
                    RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
                    requestQueue.add(stringRequest);
                }
            }
        });
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        Intent intent = o.getData();
                        loginBinding.edtsdt.setText(intent.getStringExtra("sdt"));
                        loginBinding.etPassword.setText(intent.getStringExtra("Password"));
                    }
                }
        );
        loginBinding.btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
                activityResultLauncher.launch(intent);
            }
        });
    }
}