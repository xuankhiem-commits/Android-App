package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.MODEL.NHOMSANPHAM;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.example.trangsuc.TrangSucChudeActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class NhomSPAdapter extends RecyclerView.Adapter<NhomSPViewHolder> {
    Context context;
    ArrayList<NHOMSANPHAM> nhomArr;

    public NhomSPAdapter(Context context, ArrayList<NHOMSANPHAM> nhomArr) {
        this.context = context;
        this.nhomArr = nhomArr;
    }


    @NonNull
    @Override
    public NhomSPViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new NhomSPViewHolder(LayoutInflater.from(context).inflate(R.layout.item_nhomsanpham,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull NhomSPViewHolder holder, int position) {
        NHOMSANPHAM nhomsanpham = nhomArr.get(position);
        holder.tvTennhom.setText(nhomsanpham.tennhom);
        Picasso.get().load(SERVER.server_img + nhomsanpham.hinhnhom).placeholder(R.drawable.no_image).into(holder.imgHinhnhom);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TrangSucChudeActivity.class);
                intent.putExtra("NHOMSANPHAM",nhomsanpham.manhom);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return nhomArr.size();
    }
}

class NhomSPViewHolder extends RecyclerView.ViewHolder{

    ImageView imgHinhnhom;
    TextView tvTennhom;
    public NhomSPViewHolder(@NonNull View itemView) {
        super(itemView);

        imgHinhnhom = itemView.findViewById(R.id.imgHinhnhom);
        tvTennhom = itemView.findViewById(R.id.tvTennhom);
    }
}