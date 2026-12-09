package com.skillforge.app.ui.tree;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.skillforge.app.R;
import com.skillforge.app.models.ResourceDto;

import java.util.ArrayList;
import java.util.List;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ViewHolder> {

    private final Context context;
    private List<ResourceDto> resources = new ArrayList<>();

    public ResourceAdapter(Context context) {
        this.context = context;
    }

    public void setResources(List<ResourceDto> resources) {
        this.resources = resources != null ? resources : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_resource, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ResourceDto item = resources.get(position);
        holder.titleText.setText(item.getTitle());
        holder.descriptionText.setText(item.getDescription() != null ? item.getDescription() : "");
        holder.typeChip.setText(item.getResourceType() != null ? item.getResourceType().toUpperCase() : "DOCS");

        String providerInfo = item.getProvider() != null ? item.getProvider() : "";
        if (item.isFree()) {
            providerInfo += (providerInfo.isEmpty() ? "" : " • ") + "FREE";
        }
        holder.providerText.setText(providerInfo);

        holder.openButton.setOnClickListener(v -> {
            if (item.getUrl() != null && !item.getUrl().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(item.getUrl()));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return resources.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView descriptionText;
        Chip typeChip;
        TextView providerText;
        MaterialButton openButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.resourceTitle);
            descriptionText = itemView.findViewById(R.id.resourceDescription);
            typeChip = itemView.findViewById(R.id.resourceTypeChip);
            providerText = itemView.findViewById(R.id.providerText);
            openButton = itemView.findViewById(R.id.openLinkButton);
        }
    }
}
