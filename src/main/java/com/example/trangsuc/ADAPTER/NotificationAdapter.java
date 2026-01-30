package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.BillActivity;
import com.example.trangsuc.MODEL.Notification;
import com.example.trangsuc.R;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private Context context;
    private ArrayList<Notification> notificationList;

    public NotificationAdapter(Context context, ArrayList<Notification> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);

        holder.tvMessage.setText(notification.getMessage());
        holder.tvTime.setText(getRelativeTime(notification.getTimestamp()));

        // SỬA LỖI LOGIC: Đặt đúng icon cho từng loại thông báo
        if (Notification.TYPE_CART.equals(notification.getType())) {
            holder.ivIcon.setImageResource(R.drawable.ic_baseline_shopping_cart_24);
        } else if (Notification.TYPE_FAVORITE.equals(notification.getType())) {
            holder.ivIcon.setImageResource(R.drawable.ic_baseline_favorite_24);
        } else if (Notification.TYPE_ORDER.equals(notification.getType())) {
            // Giả sử bạn đã có icon ic_receipt trong drawable
            holder.ivIcon.setImageResource(R.drawable.ic_baseline_trip_origin_24);
        } else {
            holder.ivIcon.setImageResource(R.drawable.ic_baseline_notifications_24);
        }

        // === SỰ KIỆN NHẤN VÀO THÔNG BÁO ===
        holder.itemView.setOnClickListener(v -> {
            // Kiểm tra nếu đây là thông báo đơn hàng
            if (Notification.TYPE_ORDER.equals(notification.getType())) {
                int orderId = extractOrderId(notification.getMessage());
                if (orderId != -1) {
                    // Mở màn hình BillActivity và gửi ID đơn hàng qua
                    Intent intent = new Intent(context, BillActivity.class);
                    intent.putExtra("ORDER_ID", orderId);
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "Không thể lấy chi tiết đơn hàng này", Toast.LENGTH_SHORT).show();
                }
            } 
            // Bạn có thể thêm else if để xử lý click cho các loại thông báo khác ở đây
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    private int extractOrderId(String message) {
        // Dùng regex để tìm chuỗi số nằm sau dấu #
        Pattern pattern = Pattern.compile("#(\\d+)");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            try {
                String idStr = matcher.group(1);
                if (idStr != null) {
                    return Integer.parseInt(idStr);
                }
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    private String getRelativeTime(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (days > 0) return days + " ngày trước";
        if (hours > 0) return hours + " giờ trước";
        if (minutes > 0) return minutes + " phút trước";
        return "Vừa xong";
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvMessage;
        TextView tvTime;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivNotificationIcon);
            tvMessage = itemView.findViewById(R.id.tvNotificationMessage);
            tvTime = itemView.findViewById(R.id.tvNotificationTime);
        }
    }
}
