package com.example.trangsuc;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

public class MyCustomDialog {
    Context context;
    public MyCustomDialog(Context context) {
        this.context = context;
    }
    public void ShowSuccessMessage(String type, String tilte, String message, String button){
        int color = R.color.green;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.custom_dialog,null);
        builder.setView(view);

        TextView tvTitle2 = view.findViewById(R.id.tvTitle2);
        TextView tvMessage2 = view.findViewById(R.id.tvMessage2);
        ImageView imgcloes2 = view.findViewById(R.id.imgcloes2);
        AppCompatButton btnok2 = view.findViewById(R.id.btnok2);

        AlertDialog dialog = builder.create();
        if(dialog.getWindow() != null){
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        if (type.equals("Error")) {
            color = R.color.red;
        } else if (type.equals("Warning")) {
            color = R.color.yellow;
        } else if (type.equals("Success")) {
            color = R.color.green;
        }

        tvTitle2.setText(tilte);
        tvMessage2.setText(message);
        tvTitle2.setBackground(ContextCompat.getDrawable(context,color));
        btnok2.setBackground(ContextCompat.getDrawable(context,color));

        btnok2.setTextColor(ContextCompat.getColor(context,R.color.purple_200));
        btnok2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();

    }
}