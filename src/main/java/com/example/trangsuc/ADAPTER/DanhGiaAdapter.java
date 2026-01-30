package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.MODEL.DANHGIA;
import com.example.trangsuc.R;

import java.util.ArrayList;

public class DanhGiaAdapter extends RecyclerView.Adapter<DanhGiaAdapter.ViewHolder> {
    private Context context;
    private ArrayList<DANHGIA> danhGiaList;

    public DanhGiaAdapter(Context context, ArrayList<DANHGIA> danhGiaList) {
        this.context = context;
        this.danhGiaList = danhGiaList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_danhgia, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DANHGIA dg = danhGiaList.get(position);
        holder.tvName.setText(dg.sdt);
        holder.tvDate.setText(dg.ngaydanhgia);
        holder.tvContent.setText(dg.binhluan);
        holder.rbRating.setRating(dg.diem);
    }

    @Override
    public int getItemCount() {
        return danhGiaList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvContent;
        RatingBar rbRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvContent = itemView.findViewById(R.id.tvComment);
            rbRating = itemView.findViewById(R.id.ratingBar);
        }
    }
}
