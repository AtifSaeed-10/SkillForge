package com.skillforge.app.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.skillforge.app.data.ProgressRepository;
import com.skillforge.app.databinding.FragmentProgressBinding;
import com.skillforge.app.models.EnrolledRoadmapDto;
import com.skillforge.app.models.OverallProgressDto;
import com.skillforge.app.ui.progress.ProgressAdapter;

import java.util.List;

public class ProgressFragment extends Fragment {

    private FragmentProgressBinding binding;
    private ProgressRepository progressRepository;
    private ProgressAdapter progressAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);

        progressRepository = new ProgressRepository(requireContext());
        progressAdapter = new ProgressAdapter(requireContext());

        binding.progressRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.progressRecyclerView.setAdapter(progressAdapter);

        loadOverallProgress();

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOverallProgress();
    }

    public void reloadData() {
        if (binding != null) {
            loadOverallProgress();
        }
    }

    private void loadOverallProgress() {
        if (binding == null) return;
        binding.progressIndicator.setVisibility(View.VISIBLE);

        progressRepository.getOverallProgress(new ProgressRepository.ApiCallback<OverallProgressDto>() {
            @Override
            public void onSuccess(OverallProgressDto result) {
                if (binding == null) return;
                binding.progressIndicator.setVisibility(View.GONE);
                if (result != null) {
                    binding.enrolledCountText.setText(String.valueOf(result.getEnrolledRoadmaps()));
                    binding.completedCountText.setText(String.valueOf(result.getCompletedRoadmaps()));

                    List<EnrolledRoadmapDto> roadmaps = result.getRoadmaps();
                    if (roadmaps != null && !roadmaps.isEmpty()) {
                        progressAdapter.setItems(roadmaps);
                        binding.progressRecyclerView.setVisibility(View.VISIBLE);
                        binding.emptyStateText.setVisibility(View.GONE);
                    } else {
                        binding.progressRecyclerView.setVisibility(View.GONE);
                        binding.emptyStateText.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
