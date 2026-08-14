package com.example.job;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class ApplicationAdapter
        extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> applicationList;

    public ApplicationAdapter(
            Context context,
            List<Map<String, Object>> applicationList) {

        this.context = context;
        this.applicationList = applicationList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_application,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Map<String, Object> application =
                applicationList.get(position);

        holder.tvJobTitle.setText(
                String.valueOf(
                        application.get("jobTitle")
                )
        );

        holder.tvLocation.setText(
                String.valueOf(
                        application.get("location")
                )
        );

        holder.tvStatus.setText(
                "Status: " +
                        String.valueOf(
                                application.get("status")
                        )
        );
    }

    @Override
    public int getItemCount() {
        return applicationList.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvJobTitle;
        TextView tvLocation;
        TextView tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvJobTitle =
                    itemView.findViewById(
                            R.id.tvApplicationJobTitle
                    );

            tvLocation =
                    itemView.findViewById(
                            R.id.tvApplicationLocation
                    );

            tvStatus =
                    itemView.findViewById(
                            R.id.tvApplicationStatus
                    );
        }
    }
}