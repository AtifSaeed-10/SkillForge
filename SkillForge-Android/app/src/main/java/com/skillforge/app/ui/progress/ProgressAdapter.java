package com.skillforge.app.ui.progress;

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
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.skillforge.app.R;
import com.skillforge.app.models.EnrolledRoadmapDto;
import com.skillforge.app.models.ProgressSummaryDto;
import com.skillforge.app.models.RoadmapSummaryDto;
import com.skillforge.app.ui.tree.RoadmapTreeActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ViewHolder> {

    private final Context context;
    private List<EnrolledRoadmapDto> items = new ArrayList<>();

    public ProgressAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<EnrolledRoadmapDto> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_enrolled_progress, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EnrolledRoadmapDto enrolled = items.get(position);
        RoadmapSummaryDto rm = enrolled.getRoadmap();
        ProgressSummaryDto progress = enrolled.getProgress();

        if (rm != null) {
            holder.roadmapTitle.setText(rm.getTitle());
            holder.careerSubtitle.setText(rm.getCareerTitle() + " • " + rm.getLevelName());
        }

        holder.statusChip.setText(enrolled.getStatus() != null ? enrolled.getStatus().toUpperCase() : "ACTIVE");

        if (progress != null) {
            double pct = progress.getCompletionPercentage();
            holder.percentageText.setText(String.format(Locale.getDefault(), "%.1f%%", pct));
            holder.progressBar.setProgress((int) Math.round(pct));

            holder.nodeRatioText.setText(progress.getCompletedNodes() + " / " + progress.getTotalNodes() + " Nodes Completed");
            holder.hoursRatioText.setText(progress.getEstimatedHoursCompleted() + " / " + progress.getEstimatedHoursTotal() + " Hours Completed");
        }

        holder.continueButton.setOnClickListener(v -> {
            if (rm != null) {
                Intent intent = new Intent(context, RoadmapTreeActivity.class);
                intent.putExtra(RoadmapTreeActivity.EXTRA_ROADMAP_ID, rm.getRoadmapId());
                intent.putExtra(RoadmapTreeActivity.EXTRA_ROADMAP_TITLE, rm.getTitle());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView roadmapTitle;
        TextView careerSubtitle;
        Chip statusChip;
        TextView percentageText;
        TextView nodeRatioText;
        LinearProgressIndicator progressBar;
        TextView hoursRatioText;
        MaterialButton continueButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            roadmapTitle = itemView.findViewById(R.id.roadmapTitle);
            careerSubtitle = itemView.findViewById(R.id.careerSubtitle);
            statusChip = itemView.findViewById(R.id.statusChip);
            percentageText = itemView.findViewById(R.id.percentageText);
            nodeRatioText = itemView.findViewById(R.id.nodeRatioText);
            progressBar = itemView.findViewById(R.id.progressBar);
            hoursRatioText = itemView.findViewById(R.id.hoursRatioText);
            continueButton = itemView.findViewById(R.id.continueButton);
        }
    }
}
