package com.example.saferoute.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.saferoute.R;
import com.example.saferoute.models.SavedRoute;

import java.util.List;

public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.RouteViewHolder> {

    private List<SavedRoute> routeList;

    public RouteAdapter(List<SavedRoute> routeList) {
        this.routeList = routeList;
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_route, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        SavedRoute route = routeList.get(position);
        holder.tvName.setText(route.getRouteName());
        holder.tvDetails.setText("Start: " + route.getStartLat() + ", " + route.getStartLng() + " | End: " + route.getEndLat() + ", " + route.getEndLng());
        holder.tvScore.setText("Safety Score: " + (int)route.getSafetyScore());
    }

    @Override
    public int getItemCount() {
        return routeList.size();
    }

    static class RouteViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails, tvScore;

        public RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_route_name);
            tvDetails = itemView.findViewById(R.id.tv_route_details);
            tvScore = itemView.findViewById(R.id.tv_safety_score);
        }
    }
}
