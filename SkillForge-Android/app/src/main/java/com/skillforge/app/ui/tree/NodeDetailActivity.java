package com.skillforge.app.ui.tree;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.skillforge.app.data.CatalogueRepository;
import com.skillforge.app.data.ProgressRepository;
import com.skillforge.app.databinding.ActivityNodeDetailBinding;
import com.skillforge.app.models.NodeDetailDto;
import com.skillforge.app.models.NodeProgressUpdateDto;
import com.skillforge.app.models.NodeRefDto;
import com.skillforge.app.models.ResourceDto;

import java.util.List;

public class NodeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NODE_ID = "extra_node_id";

    private ActivityNodeDetailBinding binding;
    private CatalogueRepository catalogueRepository;
    private ProgressRepository progressRepository;
    private ResourceAdapter resourceAdapter;

    private long nodeId;
    private NodeDetailDto currentNode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNodeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nodeId = getIntent().getLongExtra(EXTRA_NODE_ID, -1);
        if (nodeId == -1) {
            finish();
            return;
        }

        catalogueRepository = new CatalogueRepository(this);
        progressRepository = new ProgressRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        resourceAdapter = new ResourceAdapter(this);
        binding.resourcesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.resourcesRecyclerView.setAdapter(resourceAdapter);

        binding.startNodeButton.setOnClickListener(v -> updateStatus("started"));
        binding.completeNodeButton.setOnClickListener(v -> updateStatus("completed"));

        loadNodeDetail();
    }

    private void loadNodeDetail() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        catalogueRepository.getNodeDetail(nodeId, new CatalogueRepository.ApiCallback<NodeDetailDto>() {
            @Override
            public void onSuccess(NodeDetailDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                currentNode = result;
                displayNodeInfo(result);
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(NodeDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displayNodeInfo(NodeDetailDto node) {
        binding.nodeCodeText.setText(node.getNodeCode() != null ? node.getNodeCode() : "N");
        binding.nodeTitleText.setText(node.getTitle());
        binding.roadmapTitleText.setText(node.getRoadmapTitle() != null ? node.getRoadmapTitle() : "");
        binding.nodeDescriptionText.setText(node.getDescription() != null ? node.getDescription() : "No description provided.");

        String hours = node.getEstimatedHours() != null ? node.getEstimatedHours() + " Est. Hours" : "N/A Hours";
        binding.estimatedHoursText.setText(hours);
        binding.requiredText.setText(node.isRequired() ? "Required Skill" : "Optional Skill");

        // Status
        String status = node.getUserStatus() != null ? node.getUserStatus().toLowerCase() : "not_started";
        binding.statusChip.setText(status.replace("_", " ").toUpperCase());

        // Prerequisites
        if (node.getPrerequisites() != null && !node.getPrerequisites().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (NodeRefDto ref : node.getPrerequisites()) {
                sb.append("• ").append(ref.getNodeCode()).append(": ").append(ref.getTitle()).append("\n");
            }
            binding.prereqListText.setText(sb.toString().trim());
            binding.prereqHeaderLabel.setVisibility(View.VISIBLE);
            binding.prereqListText.setVisibility(View.VISIBLE);
        } else {
            binding.prereqHeaderLabel.setVisibility(View.GONE);
            binding.prereqListText.setVisibility(View.GONE);
        }

        // Resources
        List<ResourceDto> resources = node.getResources();
        if (resources != null && !resources.isEmpty()) {
            resourceAdapter.setResources(resources);
            binding.resourcesRecyclerView.setVisibility(View.VISIBLE);
            binding.noResourcesText.setVisibility(View.GONE);
        } else {
            binding.resourcesRecyclerView.setVisibility(View.GONE);
            binding.noResourcesText.setVisibility(View.VISIBLE);
        }
    }

    private void updateStatus(String newStatus) {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        progressRepository.updateNodeProgress(nodeId, newStatus, new ProgressRepository.ApiCallback<NodeProgressUpdateDto>() {
            @Override
            public void onSuccess(NodeProgressUpdateDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(NodeDetailActivity.this, "Status updated: " + newStatus, Toast.LENGTH_SHORT).show();
                loadNodeDetail();
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(NodeDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
