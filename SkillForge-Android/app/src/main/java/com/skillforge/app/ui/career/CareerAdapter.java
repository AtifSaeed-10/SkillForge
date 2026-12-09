package com.skillforge.app.ui.career;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.skillforge.app.R;
import com.skillforge.app.models.CareerDto;
import com.skillforge.app.models.RoadmapSummaryDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CareerAdapter extends RecyclerView.Adapter<CareerAdapter.ViewHolder> {

    private final Context context;
    private List<CareerDto> careers = new ArrayList<>();
    private Map<Long, List<RoadmapSummaryDto>> roadmapsByCareer = new HashMap<>();

    public CareerAdapter(Context context) {
        this.context = context;
    }

    public void setData(List<CareerDto> careers, Map<Long, List<RoadmapSummaryDto>> roadmapsByCareer) {
        this.careers = careers != null ? careers : new ArrayList<>();
        this.roadmapsByCareer = roadmapsByCareer != null ? roadmapsByCareer : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_career, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CareerDto item = careers.get(position);
        holder.titleText.setText(item.getTitle());
        holder.descriptionText.setText(item.getDescription() != null ? item.getDescription() : "");

        RoadmapAdapter roadmapAdapter = new RoadmapAdapter(context);
        holder.roadmapsRecyclerView.setLayoutManager(new LinearLayoutManager(context));
        holder.roadmapsRecyclerView.setAdapter(roadmapAdapter);

        List<RoadmapSummaryDto> list = roadmapsByCareer.get(item.getCareerId());
        roadmapAdapter.setRoadmaps(list);
    }

    @Override
    public int getItemCount() {
        return careers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView descriptionText;
        RecyclerView roadmapsRecyclerView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.careerTitle);
            descriptionText = itemView.findViewById(R.id.careerDescription);
            roadmapsRecyclerView = itemView.findViewById(R.id.roadmapsRecyclerView);
        }
    }
}
