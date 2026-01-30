package com.example.trangsuc.FRAGMENT;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.trangsuc.LoginActivity;
import com.example.trangsuc.OrderHistoryActivity;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.databinding.FragmentAccountBinding;

public class AccountFragment extends Fragment implements View.OnClickListener {

    private FragmentAccountBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateUserInfo();

        // Đăng ký sự kiện onClick cho các nút
        binding.btnEditProfile.setOnClickListener(this);
        binding.btnOrderHistory.setOnClickListener(this);
        binding.btnSettings.setOnClickListener(this);
        binding.btnLogout.setOnClickListener(this);
    }

    // Cập nhật thông tin người dùng lên giao diện
    private void updateUserInfo() {
        if (SERVER.user != null) {
            binding.tvUserName.setText(SERVER.user.tenkh);
            binding.tvUserEmail.setText(SERVER.user.email);
        } else {
            // Xử lý trường hợp không có thông tin người dùng
            binding.tvUserName.setText("Khách");
            binding.tvUserEmail.setText("Vui lòng đăng nhập");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Cập nhật lại tên và email mỗi khi quay lại màn hình này (sau khi sửa)
        updateUserInfo();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnEditProfile) {
            showToast("Chức năng đang được phát triển");
        } else if (id == R.id.btnOrderHistory) {
            // === MỞ MÀN HÌNH LỊCH SỬ ĐƠN HÀNG ===
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), OrderHistoryActivity.class);
                startActivity(intent);
            }
        } else if (id == R.id.btnSettings) {
            showToast("Chức năng Cài đặt");
        } else if (id == R.id.btnLogout) {
            // Xử lý đăng xuất
            SERVER.user = null;
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Tránh rò rỉ bộ nhớ
    }
}
