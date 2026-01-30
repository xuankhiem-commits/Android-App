package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.MODEL.CartItem;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private ArrayList<CartItem> cartItems;

    // Listener để thông báo cho Fragment khi có item bị xóa (để cập nhật tổng tiền)
    private OnItemRemovedListener listener;

    public interface OnItemRemovedListener {
        void onItemRemoved();
    }

    public void setOnItemRemovedListener(OnItemRemovedListener listener) {
        this.listener = listener;
    }

    public CartAdapter(Context context, ArrayList<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        // Hiển thị thông tin sản phẩm
        holder.tvName.setText(cartItem.getSanpham().tensp);
        holder.tvPrice.setText(NumberFormat.getInstance().format(cartItem.getSanpham().dongia) + " đ");
        holder.tvQuantity.setText("Số lượng: " + cartItem.getQuantity());
        Picasso.get().load(SERVER.server_img + cartItem.getSanpham().hinhanh).placeholder(R.drawable.no_image).into(holder.ivImage);

        // Xử lý sự kiện xóa sản phẩm
        holder.btnRemove.setOnClickListener(v -> {
            // 1. Lấy vị trí item cần xóa
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                // 2. Lấy ID sản phẩm
                String productIdToRemove = cartItems.get(currentPosition).getSanpham().masp;

                // 3. Xóa khỏi danh sách hiện tại và cập nhật RecyclerView
                cartItems.remove(currentPosition);
                notifyItemRemoved(currentPosition);
                notifyItemRangeChanged(currentPosition, cartItems.size());

                // 4. Xóa khỏi SharedPreferences
                removeFromSharedPreferences(productIdToRemove);

                // 5. Thông báo cho Fragment để cập nhật tổng tiền
                if (listener != null) {
                    listener.onItemRemoved();
                }

                Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeFromSharedPreferences(String productId) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("Cart", Context.MODE_PRIVATE);
        String cartJson = sharedPreferences.getString("CartItems", "{}");
        SharedPreferences.Editor editor = sharedPreferences.edit();

        try {
            JSONObject cart = new JSONObject(cartJson);
            cart.remove(productId); // Xóa sản phẩm bằng key (ID)
            editor.putString("CartItems", cart.toString());
            editor.apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage, btnRemove;
        TextView tvName, tvPrice, tvQuantity;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivCartItemImage);
            tvName = itemView.findViewById(R.id.tvCartItemName);
            tvPrice = itemView.findViewById(R.id.tvCartItemPrice);
            tvQuantity = itemView.findViewById(R.id.tvCartItemQuantity);
            btnRemove = itemView.findViewById(R.id.btnRemoveFromCart);
        }
    }
}
