package com.skillforge.app.ui.career;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.ChipGroup;
import com.skillforge.app.R;
import com.skillforge.app.data.CatalogueRepository;
import com.skillforge.app.databinding.ActivityCareersBinding;
import com.skillforge.app.models.CareerDto;
import com.skillforge.app.models.RoadmapSummaryDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CareersActivity extends AppCompatActivity {

    private ActivityCareersBinding binding;
    private CatalogueRepository catalogueRepository;
    private CareerAdapter careerAdapter;

    private List<CareerDto> allCareers = new ArrayList<>();
    private List<RoadmapSummaryDto> allRoadmaps = new ArrayList<>();
    private Long selectedLevelId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCareersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        catalogueRepository = new CatalogueRepository(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        careerAdapter = new CareerAdapter(this);
        binding.careersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.careersRecyclerView.setAdapter(careerAdapter);

        setupChipGroup();
        loadData();
    }

    private void setupChipGroup() {
        binding.levelChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipBeginner) {
                selectedLevelId = 1L;
            } else if (checkedId == R.id.chipIntermediate) {
                selectedLevelId = 2L;
            } else {
                selectedLevelId = null;
            }
            updateData();
        });
    }

    private void loadData() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        catalogueRepository.getCareers(new CatalogueRepository.ApiCallback<List<CareerDto>>() {
            @Override
            public void onSuccess(List<CareerDto> careers) {
                allCareers = careers;
                loadRoadmaps();
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(CareersActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadRoadmaps() {
        catalogueRepository.getRoadmaps(null, null, new CatalogueRepository.ApiCallback<List<RoadmapSummaryDto>>() {
            @Override
            public void onSuccess(List<RoadmapSummaryDto> roadmaps) {
                binding.progressIndicator.setVisibility(View.GONE);
                allRoadmaps = roadmaps;
                updateData();
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(CareersActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateData() {
        Map<Long, List<RoadmapSummaryDto>> roadmapsByCareer = new HashMap<>();

        for (RoadmapSummaryDto rm : allRoadmaps) {
            if (selectedLevelId != null && rm.getLevelId() != selectedLevelId) {
                continue;
            }
            long cId = rm.getCareerId();
            if (!roadmapsByCareer.containsKey(cId)) {
                roadmapsByCareer.put(cId, new ArrayList<>());
            }
            roadmapsByCareer.get(cId).add(rm);
        }

        careerAdapter.setData(allCareers, roadmapsByCareer);
    }
}
