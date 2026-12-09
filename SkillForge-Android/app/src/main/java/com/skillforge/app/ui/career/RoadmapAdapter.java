package com.skillforge.app.ui.career;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.skillforge.app.R;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.ui.tree.RoadmapTreeActivity;

import java.util.ArrayList;
import java.util.List;

public class RoadmapAdapter extends RecyclerView.Adapter<RoadmapAdapter.ViewHolder> {

    private final Context context;
    private List<RoadmapSummaryDto> roadmaps = new ArrayList<>();

    public RoadmapAdapter(Context context) {
        this.context = context;
    }

    public void setRoadmaps(List<RoadmapSummaryDto> roadmaps) {
        this.roadmaps = roadmaps != null ? roadmaps : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_roadmap, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RoadmapSummaryDto item = roadmaps.get(position);
        holder.titleText.setText(item.getTitle());
        holder.descriptionText.setText(item.getDescription() != null ? item.getDescription() : "");
        holder.levelChip.setText(item.getLevelName() != null ? item.getLevelName() : "General");
        holder.nodeCountText.setText(item.getNodeCount() + " Skill Nodes");

        if (item.getEstimatedHours() != null) {
            holder.hoursText.setText(item.getEstimatedHours() + " Est. Hours");
            holder.hoursText.setVisibility(View.VISIBLE);
        } else {
            holder.hoursText.setVisibility(View.GONE);
        }

        holder.viewTreeButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, RoadmapTreeActivity.class);
            intent.putExtra(RoadmapTreeActivity.EXTRA_ROADMAP_ID, item.getRoadmapId());
            intent.putExtra(RoadmapTreeActivity.EXTRA_ROADMAP_TITLE, item.getTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return roadmaps.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView descriptionText;
        Chip levelChip;
        TextView nodeCountText;
        TextView hoursText;
        MaterialButton viewTreeButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.roadmapTitle);
            descriptionText = itemView.findViewById(R.id.roadmapDescription);
            levelChip = itemView.findViewById(R.id.levelChip);
            nodeCountText = itemView.findViewById(R.id.nodeCountText);
            hoursText = itemView.findViewById(R.id.hoursText);
            viewTreeButton = itemView.findViewById(R.id.viewTreeButton);
        }
    }
}
