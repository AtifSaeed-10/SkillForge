package com.skillforge.app.ui.tree;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.skillforge.app.data.CatalogueRepository;
import com.skillforge.app.data.ProgressRepository;
import com.skillforge.app.databinding.ActivityRoadmapTreeBinding;
import com.skillforge.app.models.EnrollmentDto;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.models.RoadmapTreeDto;

public class RoadmapTreeActivity extends AppCompatActivity {

    public static final String EXTRA_ROADMAP_ID = "extra_roadmap_id";
    public static final String EXTRA_ROADMAP_TITLE = "extra_roadmap_title";

    private ActivityRoadmapTreeBinding binding;
    private CatalogueRepository catalogueRepository;
    private ProgressRepository progressRepository;
    private TreeNodeAdapter treeAdapter;

    private long roadmapId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoadmapTreeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        roadmapId = getIntent().getLongExtra(EXTRA_ROADMAP_ID, -1);
        String title = getIntent().getStringExtra(EXTRA_ROADMAP_TITLE);

        if (roadmapId == -1) {
            finish();
            return;
        }

        if (title != null) {
            binding.toolbar.setTitle(title);
        }

        catalogueRepository = new CatalogueRepository(this);
        progressRepository = new ProgressRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        treeAdapter = new TreeNodeAdapter(this);
        binding.treeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.treeRecyclerView.setAdapter(treeAdapter);

        binding.enrollButton.setOnClickListener(v -> enrollInRoadmap());

        loadTreeData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh tree on resume to show updated node statuses
        loadTreeData();
    }

    private void loadTreeData() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        catalogueRepository.getRoadmapTree(roadmapId, new CatalogueRepository.ApiCallback<RoadmapTreeDto>() {
            @Override
            public void onSuccess(RoadmapTreeDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                if (result != null) {
                    RoadmapSummaryDto summary = result.getRoadmap();
                    if (summary != null) {
                        String summaryText = summary.getCareerTitle() + " • " + summary.getLevelName() + " (" + summary.getNodeCount() + " nodes)";
                        binding.roadmapSummaryText.setText(summaryText);
                    }
                    if (result.getNodes() != null) {
                        treeAdapter.setRootNodes(result.getNodes());
                    }
                }
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(RoadmapTreeActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void enrollInRoadmap() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        progressRepository.enroll(roadmapId, new ProgressRepository.ApiCallback<EnrollmentDto>() {
            @Override
            public void onSuccess(EnrollmentDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(RoadmapTreeActivity.this, "Successfully enrolled!", Toast.LENGTH_SHORT).show();
                binding.enrollButton.setText("Enrolled");
                binding.enrollButton.setEnabled(false);
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(RoadmapTreeActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
