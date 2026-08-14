package com.example.job;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class MyJobsAdapter
        extends RecyclerView.Adapter<MyJobsAdapter.ViewHolder> {

    private Activity context;
    private List<Map<String, Object>> jobList;

    private FirebaseFirestore db;

    public MyJobsAdapter(
            Activity context,
            List<Map<String, Object>> jobList
    ) {

        this.context = context;
        this.jobList = jobList;

        db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_my_job,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Map<String, Object> job =
                jobList.get(position);

        holder.tvJobTitle.setText(
                "Job Title: " +
                        getValue(job, "jobTitle")
        );

        holder.tvCategory.setText(
                "Category: " +
                        getValue(job, "category")
        );

        holder.tvJobType.setText(
                "Job Type: " +
                        getValue(job, "jobType")
        );

        holder.tvLocation.setText(
                "Location: " +
                        getValue(job, "location")
        );

        holder.tvSalary.setText(
                "Salary: " +
                        getValue(job, "salary")
        );

        holder.tvStatus.setText(
                "Status: " +
                        getValue(job, "status")
        );
        String status = getValue(job, "status");

        if ("closed".equalsIgnoreCase(status)) {

            holder.btnToggleStatus.setText("Reopen Job");

        } else {

            holder.btnToggleStatus.setText("Close Job");
        }

        holder.btnToggleStatus.setOnClickListener(v -> {

            String newStatus;

            if ("closed".equalsIgnoreCase(status)) {

                newStatus = "active";

            } else {

                newStatus = "closed";
            }

            String jobId =
                    getValue(job, "documentId");

            db.collection("jobs")
                    .document(jobId)
                    .update("status", newStatus)
                    .addOnSuccessListener(unused -> {

                        job.put("status", newStatus);

                        holder.tvStatus.setText(
                                "Status: " + newStatus
                        );

                        if ("closed".equalsIgnoreCase(newStatus)) {

                            holder.btnToggleStatus.setText(
                                    "Reopen Job"
                            );

                        } else {

                            holder.btnToggleStatus.setText(
                                    "Close Job"
                            );
                        }
                    });
        });
        holder.btnEditJob.setOnClickListener(v -> {

            String jobId =
                    getValue(job, "documentId");

            Intent intent = new Intent(
                    context,
                    EditJobActivity.class
            );

            intent.putExtra(
                    "jobId",
                    jobId
            );

            context.startActivity(intent);
        });

        holder.btnDeleteJob.setOnClickListener(v -> {

            String jobId =
                    getValue(job, "documentId");

            new AlertDialog.Builder(context)
                    .setTitle("Delete Job")
                    .setMessage(
                            "Are you sure you want to delete this job?"
                    )
                    .setNegativeButton(
                            "Cancel",
                            null
                    )
                    .setPositiveButton(
                            "Delete",
                            (dialog, which) -> {

                                db.collection("jobs")
                                        .document(jobId)
                                        .delete()
                                        .addOnSuccessListener(unused -> {

                                            int currentPosition =
                                                    holder.getAdapterPosition();

                                            if (currentPosition !=
                                                    RecyclerView.NO_POSITION) {

                                                jobList.remove(
                                                        currentPosition
                                                );

                                                notifyItemRemoved(
                                                        currentPosition
                                                );
                                            }
                                        });
                            })
                    .show();
        });
    }

    private String getValue(
            Map<String, Object> job,
            String key
    ) {

        Object value = job.get(key);

        return value == null
                ? ""
                : String.valueOf(value);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvJobTitle;
        TextView tvCategory;
        TextView tvJobType;
        TextView tvLocation;
        TextView tvSalary;
        TextView tvStatus;

        Button btnEditJob;
        Button btnDeleteJob;
        Button btnToggleStatus;

        public ViewHolder(@NonNull View itemView) {

            super(itemView);

            tvJobTitle =
                    itemView.findViewById(
                            R.id.tvJobTitle
                    );
            btnToggleStatus =
                    itemView.findViewById(
                            R.id.btnToggleStatus
                    );
            tvCategory =
                    itemView.findViewById(
                            R.id.tvCategory
                    );

            tvJobType =
                    itemView.findViewById(
                            R.id.tvJobType
                    );

            tvLocation =
                    itemView.findViewById(
                            R.id.tvLocation
                    );

            tvSalary =
                    itemView.findViewById(
                            R.id.tvSalary
                    );

            tvStatus =
                    itemView.findViewById(
                            R.id.tvStatus
                    );

            btnEditJob =
                    itemView.findViewById(
                            R.id.btnEditJob
                    );

            btnDeleteJob =
                    itemView.findViewById(
                            R.id.btnDeleteJob
                    );
        }
    }
}