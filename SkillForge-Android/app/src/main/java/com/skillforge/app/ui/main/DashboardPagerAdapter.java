package com.skillforge.app.ui.main;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.skillforge.app.ui.main.fragments.CareersFragment;
import com.skillforge.app.ui.main.fragments.OverviewFragment;
import com.skillforge.app.ui.main.fragments.ProgressFragment;

public class DashboardPagerAdapter extends FragmentStateAdapter {

    private final OverviewFragment overviewFragment = new OverviewFragment();
    private final CareersFragment careersFragment = new CareersFragment();
    private final ProgressFragment progressFragment = new ProgressFragment();

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return careersFragment;
            case 2:
                return progressFragment;
            case 0:
            default:
                return overviewFragment;
        }
    }

    public void reloadTabContent(int position) {
        if (position == 1) {
            careersFragment.reloadData();
        } else if (position == 2) {
            progressFragment.reloadData();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
