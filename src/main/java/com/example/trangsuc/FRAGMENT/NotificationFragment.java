package com.example.trangsuc.FRAGMENT;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trangsuc.ADAPTER.NotificationAdapter;
import com.example.trangsuc.MODEL.Notification;
import com.example.trangsuc.databinding.FragmentNotificationBinding;

import java.util.ArrayList;
import java.util.Collections;

public class NotificationFragment extends Fragment {

    private FragmentNotificationBinding binding;
    private ArrayList<Notification> notificationList = new ArrayList<>();
    private NotificationAdapter notificationAdapter;

    // Đây là nơi bạn sẽ lưu trữ thông báo, tạm thời dùng một danh sách tĩnh
    // Trong thực tế, bạn sẽ dùng SharedPreferences hoặc SQLite
    public static ArrayList<Notification> staticNotificationList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadNotifications();
    }

    private void setupRecyclerView() {
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(getContext()));
        // Sắp xếp danh sách để thông báo mới nhất luôn ở trên cùng
        Collections.reverse(staticNotificationList);
        notificationAdapter = new NotificationAdapter(getContext(), staticNotificationList);
        binding.rvNotifications.setAdapter(notificationAdapter);
    }

    private void loadNotifications() {
        // Kiểm tra xem có thông báo nào không để hiển thị giao diện phù hợp
        if (staticNotificationList.isEmpty()) {
            binding.rvNotifications.setVisibility(View.GONE);
            binding.layoutEmptyNotifications.setVisibility(View.VISIBLE);
        } else {
            binding.rvNotifications.setVisibility(View.VISIBLE);
            binding.layoutEmptyNotifications.setVisibility(View.GONE);
        }
    }

    // Phương thức tĩnh để các nơi khác trong app có thể thêm thông báo
    public static void addNotification(Notification notification) {
        staticNotificationList.add(notification);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại và cập nhật danh sách mỗi khi người dùng quay lại tab này
        if(notificationAdapter != null){
             Collections.reverse(staticNotificationList);
             notificationAdapter.notifyDataSetChanged();
             loadNotifications();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Tránh rò rỉ bộ nhớ
    }
}
