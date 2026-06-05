package com.example.saferoute.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.saferoute.R;
import com.example.saferoute.models.Hazard;

import java.util.List;

public class HazardAdapter extends RecyclerView.Adapter<HazardAdapter.HazardViewHolder> {

    private List<Hazard> hazardList;

    public HazardAdapter(List<Hazard> hazardList) {
        this.hazardList = hazardList;
    }

    @NonNull
    @Override
    public HazardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hazard, parent, false);
        return new HazardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HazardViewHolder holder, int position) {
        Hazard hazard = hazardList.get(position);
        holder.tvType.setText(hazard.getType());
        holder.tvDesc.setText(hazard.getDescription());
    }

    @Override
    public int getItemCount() {
        return hazardList.size();
    }

    static class HazardViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDesc;

        public HazardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tv_hazard_type);
            tvDesc = itemView.findViewById(R.id.tv_hazard_desc);
        }
    }
}
