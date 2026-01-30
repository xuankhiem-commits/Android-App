package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.MODEL.BillProduct;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;

public class BillProductAdapter extends RecyclerView.Adapter<BillProductAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<BillProduct> productList;

    public BillProductAdapter(Context context, ArrayList<BillProduct> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bill_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BillProduct product = productList.get(position);

        holder.tvProductName.setText(product.tenSP);
        holder.tvProductQuantity.setText("Số lượng: " + product.soLuong);
        holder.tvProductPrice.setText(NumberFormat.getInstance().format(product.donGia * product.soLuong) + " đ");

        Picasso.get()
                .load(SERVER.server_img + product.hinhAnh)
                .placeholder(R.drawable.no_image)
                .into(holder.ivProductImage);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductQuantity;
        TextView tvProductPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivBillProductImage);
            tvProductName = itemView.findViewById(R.id.tvBillProductName);
            tvProductQuantity = itemView.findViewById(R.id.tvBillProductQuantity);
            tvProductPrice = itemView.findViewById(R.id.tvBillProductPrice);
        }
    }
}
