package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.BillActivity;
import com.example.trangsuc.MODEL.OrderHistory;
import com.example.trangsuc.R;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<OrderHistory> orderList;

    public OrderHistoryAdapter(Context context, ArrayList<OrderHistory> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderHistory order = orderList.get(position);

        holder.tvOrderId.setText("Đơn hàng #" + order.maHD);
        holder.tvOrderDate.setText("Ngày đặt: " + formatDate(order.ngayLapHD));
        holder.tvOrderTotal.setText(NumberFormat.getInstance().format(order.tongTien) + " đ");

        // Bắt sự kiện khi người dùng nhấn vào một đơn hàng
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BillActivity.class);
            // Gửi ID của đơn hàng qua cho màn hình BillActivity
            intent.putExtra("ORDER_ID", order.maHD);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    private String formatDate(String dateString) {
        try {
            SimpleDateFormat fromServer = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat toUser = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault());
            Date date = fromServer.parse(dateString);
            if (date != null) {
                return toUser.format(date);
            }
        } catch (ParseException e) {
            return dateString;
        }
        return dateString;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderDate, tvOrderTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvHistoryOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvHistoryOrderDate);
            tvOrderTotal = itemView.findViewById(R.id.tvHistoryOrderTotal);
        }
    }
}
