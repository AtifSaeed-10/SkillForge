package com.skillforge.app.ui.progress;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.skillforge.app.data.ProgressRepository;
import com.skillforge.app.databinding.ActivityProgressBinding;
import com.skillforge.app.models.EnrolledRoadmapDto;
import com.skillforge.app.models.OverallProgressDto;

import java.util.List;

public class ProgressActivity extends AppCompatActivity {

    private ActivityProgressBinding binding;
    private ProgressRepository progressRepository;
    private ProgressAdapter progressAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProgressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        progressRepository = new ProgressRepository(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        progressAdapter = new ProgressAdapter(this);
        binding.progressRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.progressRecyclerView.setAdapter(progressAdapter);

        loadOverallProgress();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOverallProgress();
    }

    private void loadOverallProgress() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        progressRepository.getOverallProgress(new ProgressRepository.ApiCallback<OverallProgressDto>() {
            @Override
            public void onSuccess(OverallProgressDto result) {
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
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(ProgressActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
