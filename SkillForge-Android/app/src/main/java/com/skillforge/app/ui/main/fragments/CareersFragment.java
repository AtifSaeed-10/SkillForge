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

import com.skillforge.app.R;
import com.skillforge.app.data.CatalogueRepository;
import com.skillforge.app.databinding.FragmentCareersBinding;
import com.skillforge.app.models.CareerDto;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.ui.career.CareerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CareersFragment extends Fragment {

    private FragmentCareersBinding binding;
    private CatalogueRepository catalogueRepository;
    private CareerAdapter careerAdapter;

    private List<CareerDto> allCareers = new ArrayList<>();
    private List<RoadmapSummaryDto> allRoadmaps = new ArrayList<>();
    private Long selectedLevelId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCareersBinding.inflate(inflater, container, false);

        catalogueRepository = new CatalogueRepository(requireContext());
        careerAdapter = new CareerAdapter(requireContext());

        binding.careersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.careersRecyclerView.setAdapter(careerAdapter);

        setupChipGroup();
        loadData();

        return binding.getRoot();
    }

    public void reloadData() {
        if (binding != null) {
            loadData();
        }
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
                if (binding == null) return;
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadRoadmaps() {
        catalogueRepository.getRoadmaps(null, null, new CatalogueRepository.ApiCallback<List<RoadmapSummaryDto>>() {
            @Override
            public void onSuccess(List<RoadmapSummaryDto> roadmaps) {
                if (binding == null) return;
                binding.progressIndicator.setVisibility(View.GONE);
                allRoadmaps = roadmaps;
                updateData();
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
