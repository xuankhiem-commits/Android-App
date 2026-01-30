package com.example.trangsuc.ADAPTER;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

public class ViewPager2MainAdapter extends FragmentStateAdapter {

    ArrayList<Fragment> arrayAdapter;

    public ViewPager2MainAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, ArrayList<Fragment> arrayAdapter) {
        super(fragmentManager, lifecycle);
        this.arrayAdapter = arrayAdapter;
    }


    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return arrayAdapter.get(position);
    }

    @Override
    public int getItemCount() {
        return arrayAdapter.size();
    }
}
