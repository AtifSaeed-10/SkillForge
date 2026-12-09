package com.skillforge.app.ui.goals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.skillforge.app.R;
import com.skillforge.app.models.GoalDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.ViewHolder> {

    private final Context context;
    private List<GoalDto> goals = new ArrayList<>();

    public GoalAdapter(Context context) {
        this.context = context;
    }

    public void setGoals(List<GoalDto> goals) {
        this.goals = goals != null ? goals : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_goal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GoalDto item = goals.get(position);
        holder.weekStartText.setText("Week of " + item.getWeekStart());
        holder.percentageText.setText(String.format(Locale.getDefault(), "%.1f%%", item.getProgressPercentage()));
        holder.progressBar.setProgress((int) Math.round(item.getProgressPercentage()));
        holder.hoursSummaryText.setText(String.format(Locale.getDefault(), "%.1f / %.1f Hours Done", item.getCompletedHours(), item.getTargetHours()));
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView weekStartText;
        TextView percentageText;
        LinearProgressIndicator progressBar;
        TextView hoursSummaryText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            weekStartText = itemView.findViewById(R.id.weekStartText);
            percentageText = itemView.findViewById(R.id.percentageText);
            progressBar = itemView.findViewById(R.id.progressBar);
            hoursSummaryText = itemView.findViewById(R.id.hoursSummaryText);
        }
    }
}
