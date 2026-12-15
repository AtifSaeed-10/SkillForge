package com.skillforge.app.ui.main.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.skillforge.app.R;
import com.skillforge.app.databinding.FragmentOverviewBinding;
import com.skillforge.app.ui.career.CareersActivity;
import com.skillforge.app.ui.goals.WeeklyGoalsActivity;
import com.skillforge.app.ui.progress.ProgressActivity;

public class OverviewFragment extends Fragment {

    private FragmentOverviewBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOverviewBinding.inflate(inflater, container, false);

        binding.cardCareer.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CareersActivity.class)));
        binding.cardTree.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CareersActivity.class)));
        binding.cardResources.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CareersActivity.class)));
        binding.cardProgress.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProgressActivity.class)));
        binding.cardGoals.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WeeklyGoalsActivity.class)));
        setupModule(binding.cardProjects, R.string.module_projects);

        return binding.getRoot();
    }

    private void setupModule(View card, @StringRes final int titleRes) {
        card.setOnClickListener(v -> Snackbar.make(
                binding.getRoot(),
                getString(R.string.module_coming_soon, getString(titleRes)),
                Snackbar.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
