package com.skillforge.app.ui.goals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.skillforge.app.R;
import com.skillforge.app.models.GoalDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.ViewHolder> {

    public interface OnGoalListener {
        void onViewDetails(GoalDto goal);
        void onEditGoal(GoalDto goal);
        void onDeleteGoal(GoalDto goal);
    }

    private final Context context;
    private List<GoalDto> goals = new ArrayList<>();
    private OnGoalListener listener;
    private int contextMenuPosition = -1;

    public GoalAdapter(Context context) {
        this.context = context;
    }

    public void setOnGoalListener(OnGoalListener listener) {
        this.listener = listener;
    }

    public void setGoals(List<GoalDto> goals) {
        this.goals = goals != null ? goals : new ArrayList<>();
        notifyDataSetChanged();
    }

    public GoalDto getGoalAt(int position) {
        if (position >= 0 && position < goals.size()) {
            return goals.get(position);
        }
        return null;
    }

    public int getContextMenuPosition() {
        return contextMenuPosition;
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

        // Long click sets context menu position
        holder.itemView.setOnLongClickListener(v -> {
            contextMenuPosition = holder.getAdapterPosition();
            return false; // let Activity handle context menu inflation
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDetails(item);
            }
        });

        // Popup Menu overflow button
        holder.btnOverflow.setOnClickListener(v -> showPopupMenu(v, item));
    }

    private void showPopupMenu(View view, GoalDto item) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.goal_item_popup_menu);
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (listener == null) return false;
            int itemId = menuItem.getItemId();
            if (itemId == R.id.action_popup_view_details) {
                listener.onViewDetails(item);
                return true;
            } else if (itemId == R.id.action_popup_edit) {
                listener.onEditGoal(item);
                return true;
            } else if (itemId == R.id.action_popup_delete) {
                listener.onDeleteGoal(item);
                return true;
            }
            return false;
        });
        popupMenu.show();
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
        ImageView btnOverflow;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            weekStartText = itemView.findViewById(R.id.weekStartText);
            percentageText = itemView.findViewById(R.id.percentageText);
            progressBar = itemView.findViewById(R.id.progressBar);
            hoursSummaryText = itemView.findViewById(R.id.hoursSummaryText);
            btnOverflow = itemView.findViewById(R.id.btnOverflow);
        }
    }
}
