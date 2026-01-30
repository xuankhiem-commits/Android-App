package com.example.trangsuc.ADAPTER;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.FRAGMENT.NotificationFragment;
import com.example.trangsuc.MODEL.Notification;
import com.example.trangsuc.MODEL.SANPHAM;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.TrangSucChitietActivity;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class TrangSucAdapter extends RecyclerView.Adapter<TrangSucViewHolder> {
    private final Context context;
    private final ArrayList<SANPHAM> spArr;

    private final SharedPreferences sharedPreferences;
    private Set<String> favoriteIds;
    private final String PREF_NAME = "FavoriteProducts";
    private final String KEY_FAVORITES = "FavoriteIDs";

    public static final String ACTION_FAVORITE_CHANGED = "com.example.trangsuc.FAVORITE_CHANGED";

    private final BroadcastReceiver favoriteChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            favoriteIds = new HashSet<>(sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>()));
            notifyDataSetChanged();
        }
    };

    public TrangSucAdapter(Context context, ArrayList<SANPHAM> spArr) {
        this.context = context;
        this.spArr = spArr;
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.favoriteIds = new HashSet<>(sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>()));

        LocalBroadcastManager.getInstance(context).registerReceiver(favoriteChangeReceiver, new IntentFilter(ACTION_FAVORITE_CHANGED));
    }

    @NonNull
    @Override
    public TrangSucViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trangsuc, parent, false);
        return new TrangSucViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrangSucViewHolder holder, int position) {
        SANPHAM sanpham = spArr.get(position);

        holder.tvTensanpham.setText(sanpham.tensp.length() > 25 ? sanpham.tensp.substring(0, 12) + "..." : sanpham.tensp);
        holder.tvGiasanpham.setText(NumberFormat.getInstance().format(Double.parseDouble(sanpham.dongia + "")));
        Picasso.get().load(SERVER.server_img + sanpham.hinhanh).placeholder(R.drawable.no_image).into(holder.imgHinhsanpham);

        if (favoriteIds.contains(sanpham.masp)) {
            holder.imgFavorite.setImageResource(R.drawable.ic_baseline_favorite_24);
        } else {
            holder.imgFavorite.setImageResource(R.drawable.ic_heart);
        }

        holder.imgFavorite.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            boolean isCurrentlyFavorite = favoriteIds.contains(sanpham.masp);

            if (isCurrentlyFavorite) {
                favoriteIds.remove(sanpham.masp);
                // Có thể thêm thông báo "Đã xóa khỏi Yêu thích" ở đây nếu muốn
            } else {
                favoriteIds.add(sanpham.masp);
                // === GỬI THÔNG BÁO KHI THÊM VÀO YÊU THÍCH ===
                String message = "Đã thêm '" + sanpham.tensp + "' vào danh sách Yêu thích.";
                NotificationFragment.addNotification(new Notification(message, System.currentTimeMillis(), Notification.TYPE_FAVORITE));
            }
            editor.putStringSet(KEY_FAVORITES, favoriteIds);
            editor.apply();

            Intent intent = new Intent(ACTION_FAVORITE_CHANGED);
            LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TrangSucChitietActivity.class);
            intent.putExtra("SANPHAM", sanpham);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return spArr.size();
    }

    public void unregisterReceiver() {
        LocalBroadcastManager.getInstance(context).unregisterReceiver(favoriteChangeReceiver);
    }

    // Tạm thời để trống hàm này để tránh lỗi biên dịch ở FavoriteFragment
    public void setOnFavoriteRemovedListener(Object o) {
    }
}

class TrangSucViewHolder extends RecyclerView.ViewHolder {
    ImageView imgHinhsanpham;
    TextView tvTensanpham;
    TextView tvGiasanpham;
    ImageView imgFavorite;

    public TrangSucViewHolder(@NonNull View itemView) {
        super(itemView);
        imgHinhsanpham = itemView.findViewById(R.id.imgHinhsanpham);
        tvTensanpham = itemView.findViewById(R.id.tvTensanpham);
        tvGiasanpham = itemView.findViewById(R.id.tvGiasanpham);
        imgFavorite = itemView.findViewById(R.id.imgFavorite);
    }
}
