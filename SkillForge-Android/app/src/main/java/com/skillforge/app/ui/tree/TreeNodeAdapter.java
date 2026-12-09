package com.skillforge.app.ui.tree;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.skillforge.app.R;
import com.skillforge.app.models.TreeNodeDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TreeNodeAdapter extends RecyclerView.Adapter<TreeNodeAdapter.ViewHolder> {

    public static class FlatNode {
        public final TreeNodeDto node;
        public final int depth;
        public final boolean hasChildren;

        public FlatNode(TreeNodeDto node, int depth, boolean hasChildren) {
            this.node = node;
            this.depth = depth;
            this.hasChildren = hasChildren;
        }
    }

    private final Context context;
    private List<TreeNodeDto> rootNodes = new ArrayList<>();
    private List<FlatNode> visibleNodes = new ArrayList<>();
    private final Set<Long> expandedNodeIds = new HashSet<>();

    public TreeNodeAdapter(Context context) {
        this.context = context;
    }

    public void setRootNodes(List<TreeNodeDto> rootNodes) {
        this.rootNodes = rootNodes != null ? rootNodes : new ArrayList<>();
        // By default expand top level nodes
        for (TreeNodeDto node : this.rootNodes) {
            expandedNodeIds.add(node.getNodeId());
        }
        rebuildVisibleList();
    }

    private void rebuildVisibleList() {
        visibleNodes.clear();
        for (TreeNodeDto root : rootNodes) {
            addNodeAndChildren(root, 0);
        }
        notifyDataSetChanged();
    }

    private void addNodeAndChildren(TreeNodeDto node, int depth) {
        boolean hasChildren = node.getChildren() != null && !node.getChildren().isEmpty();
        visibleNodes.add(new FlatNode(node, depth, hasChildren));

        if (hasChildren && expandedNodeIds.contains(node.getNodeId())) {
            for (TreeNodeDto child : node.getChildren()) {
                addNodeAndChildren(child, depth + 1);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tree_node, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FlatNode flat = visibleNodes.get(position);
        TreeNodeDto node = flat.node;

        // Indent based on depth
        int paddingStartInDp = 12 + (flat.depth * 20);
        int paddingPx = Math.round(paddingStartInDp * context.getResources().getDisplayMetrics().density);
        holder.nodeContainer.setPadding(paddingPx, holder.nodeContainer.getPaddingTop(),
                holder.nodeContainer.getPaddingRight(), holder.nodeContainer.getPaddingBottom());

        holder.nodeCodeText.setText(node.getNodeCode() != null ? node.getNodeCode() : "N");
        holder.nodeTitleText.setText(node.getTitle());
        holder.nodeTypeText.setText(node.getNodeType() != null ? node.getNodeType().toUpperCase() : "SKILL");

        // Expand/Collapse icon
        if (flat.hasChildren) {
            holder.expandIcon.setVisibility(View.VISIBLE);
            boolean isExpanded = expandedNodeIds.contains(node.getNodeId());
            holder.expandIcon.setRotation(isExpanded ? 90 : 270);
            holder.expandIcon.setOnClickListener(v -> {
                if (isExpanded) {
                    expandedNodeIds.remove(node.getNodeId());
                } else {
                    expandedNodeIds.add(node.getNodeId());
                }
                rebuildVisibleList();
            });
        } else {
            holder.expandIcon.setVisibility(View.GONE);
        }

        // Status badge & styling
        String status = node.getUserStatus() != null ? node.getUserStatus().toLowerCase() : "not_started";
        if ("completed".equals(status)) {
            holder.statusChip.setText("Completed");
            holder.statusChip.setChipBackgroundColorResource(R.color.sf_primary);
            holder.statusChip.setTextColor(ContextCompat.getColor(context, R.color.sf_on_primary));
        } else if ("started".equals(status) || "in_progress".equals(status)) {
            holder.statusChip.setText("In Progress");
            holder.statusChip.setChipBackgroundColorResource(android.R.color.holo_blue_light);
            holder.statusChip.setTextColor(ContextCompat.getColor(context, android.R.color.white));
        } else {
            holder.statusChip.setText("Not Started");
            holder.statusChip.setChipBackgroundColorResource(android.R.color.darker_gray);
            holder.statusChip.setTextColor(ContextCompat.getColor(context, android.R.color.white));
        }

        // Prerequisites check
        if (node.getPrerequisites() != null && !node.getPrerequisites().isEmpty()) {
            holder.prereqInfoText.setText(node.getPrerequisites().size() + " Prereq(s)");
            holder.prereqInfoText.setVisibility(View.VISIBLE);
        } else {
            holder.prereqInfoText.setVisibility(View.GONE);
        }

        // Click to view Node Details
        holder.nodeCard.setOnClickListener(v -> {
            Intent intent = new Intent(context, NodeDetailActivity.class);
            intent.putExtra(NodeDetailActivity.EXTRA_NODE_ID, node.getNodeId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return visibleNodes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View nodeCard;
        LinearLayout nodeContainer;
        TextView nodeCodeText;
        TextView nodeTitleText;
        TextView nodeTypeText;
        TextView prereqInfoText;
        Chip statusChip;
        ImageView expandIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nodeCard = itemView.findViewById(R.id.nodeCard);
            nodeContainer = itemView.findViewById(R.id.nodeContainer);
            nodeCodeText = itemView.findViewById(R.id.nodeCodeText);
            nodeTitleText = itemView.findViewById(R.id.nodeTitleText);
            nodeTypeText = itemView.findViewById(R.id.nodeTypeText);
            prereqInfoText = itemView.findViewById(R.id.prereqInfoText);
            statusChip = itemView.findViewById(R.id.statusChip);
            expandIcon = itemView.findViewById(R.id.expandIcon);
        }
    }
}
