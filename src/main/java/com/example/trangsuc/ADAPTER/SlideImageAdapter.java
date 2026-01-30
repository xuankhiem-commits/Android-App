package com.example.trangsuc.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trangsuc.MODEL.HINH;
import com.example.trangsuc.R;
import com.example.trangsuc.SERVER;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class SlideImageAdapter extends RecyclerView.Adapter<ImageViewHolder> {
    Context context;

    ArrayList<HINH> hctArr;

    public SlideImageAdapter(Context context, ArrayList<HINH> hctArr) {
        this.context = context;
        this.hctArr = hctArr;
    }


    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ImageViewHolder(LayoutInflater.from(context).inflate(R.layout.item_trangsucct, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        HINH hinh= hctArr.get(position);
        Picasso.get().load(SERVER.server_img + hinh.hinhchitiet).placeholder(R.drawable.no_image).into(holder.imgHinhCT);
    }

    @Override
    public int getItemCount() {
        return hctArr.size();
    }
}

class ImageViewHolder extends RecyclerView.ViewHolder{
    ImageView imgHinhCT;

    public ImageViewHolder(@NonNull View itemView) {
        super(itemView);
        imgHinhCT = itemView.findViewById(R.id.imghct);
    }
}
