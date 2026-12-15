package com.aiproj.educar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.RouteViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Route route);
    }

    private List<Route> routeList;
    private OnItemClickListener listener;

    public RouteAdapter(List<Route> routeList) {
        this.routeList = routeList != null ? routeList : new ArrayList<>();
    }

    public RouteAdapter(List<Route> routeList, OnItemClickListener listener) {
        this.routeList = routeList != null ? routeList : new ArrayList<>();
        this.listener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setRoutes(List<Route> routes) {
        this.routeList = routes != null ? routes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.route_card_layout, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        Route route = routeList.get(position);
        holder.bind(route, listener);
    }

    @Override
    public int getItemCount() {
        return routeList.size();
    }

    public static class RouteViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvOrigin;
        private final TextView tvDestination;
        private final TextView tvDepartment;
        private final TextView tvArrival;

        public RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrigin = itemView.findViewById(R.id.tvOrigin);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDepartment = itemView.findViewById(R.id.tvDepartment);
            tvArrival = itemView.findViewById(R.id.tvArrival);
        }

        public void bind(final Route route, final OnItemClickListener listener) {
            if (route != null) {
                if (tvOrigin != null) {
                    tvOrigin.setText(route.getOrigin() != null ? route.getOrigin() : "");
                }
                if (tvDestination != null) {
                    tvDestination.setText(route.getDestination() != null ? route.getDestination() : "");
                }
                if (tvDepartment != null) {
                    tvDepartment.setText(formatTime(route.getDepartmentTime()));
                }
                if (tvArrival != null) {
                    tvArrival.setText(formatTime(route.getArrivalTime()));
                }
            }

            itemView.setOnClickListener(v -> {
                if (listener != null && route != null) {
                    listener.onItemClick(route);
                }
            });
        }

        private String formatTime(String timeStr) {
            if (timeStr == null || timeStr.trim().isEmpty()) {
                return "";
            }
            String trimmed = timeStr.trim();
            String[] parts = trimmed.split(":");
            if (parts.length >= 2) {
                return parts[0] + ":" + parts[1];
            }
            return trimmed;
        }
    }
}
