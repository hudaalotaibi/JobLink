package com.example.job;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class SavedJobAdapter
        extends RecyclerView.Adapter<SavedJobAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> savedJobList;

    private FirebaseFirestore db;

    public SavedJobAdapter(
            Context context,
            List<Map<String, Object>> savedJobList) {

        this.context = context;
        this.savedJobList = savedJobList;

        db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_saved_job,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Map<String, Object> job =
                savedJobList.get(position);

        holder.tvJobTitle.setText(
                String.valueOf(
                        job.get("jobTitle")
                )
        );
        holder.tvCompanyName.setText(
                "Company: " + String.valueOf(job.get("companyName"))
        );
        holder.tvCategory.setText(
                String.valueOf(
                        job.get("category")
                )
        );

        holder.tvLocation.setText(
                String.valueOf(
                        job.get("location")
                )
        );

        holder.tvJobType.setText(
                String.valueOf(
                        job.get("jobType")
                )
        );

        holder.tvSalary.setText(
                "Salary: " +
                        String.valueOf(
                                job.get("salary")
                        )
        );

        // View Job
        holder.btnViewJob.setOnClickListener(v -> {

            String jobId =
                    String.valueOf(
                            job.get("jobId")
                    );

            Intent intent = new Intent(
                    context,
                    JobDetailsActivity.class
            );

            intent.putExtra(
                    "jobId",
                    jobId
            );

            context.startActivity(intent);
        });

        // Remove
        holder.btnRemoveJob.setOnClickListener(v -> {

            String jobId =
                    String.valueOf(
                            job.get("jobId")
                    );

            String jobSeekerId =
                    String.valueOf(
                            job.get("jobSeekerId")
                    );

            String documentId =
                    jobSeekerId + "_" + jobId;

            db.collection("savedJobs")
                    .document(documentId)
                    .delete()
                    .addOnSuccessListener(unused -> {

                        int currentPosition =
                                holder.getAdapterPosition();

                        if (currentPosition !=
                                RecyclerView.NO_POSITION) {

                            savedJobList.remove(
                                    currentPosition
                            );

                            notifyItemRemoved(
                                    currentPosition
                            );
                        }

                        Toast.makeText(
                                context,
                                "Job removed from saved jobs",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(
                                context,
                                "Failed to remove job: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });
    }

    @Override
    public int getItemCount() {

        return savedJobList.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvCompanyName;
        TextView tvJobTitle;
        TextView tvCategory;
        TextView tvLocation;
        TextView tvJobType;
        TextView tvSalary;

        Button btnViewJob;
        Button btnRemoveJob;

        public ViewHolder(
                @NonNull View itemView) {

            super(itemView);

            tvJobTitle =
                    itemView.findViewById(
                            R.id.tvSavedJobTitle
                    );
            tvCompanyName = itemView.findViewById(R.id.tvCompanyName);
            tvCategory =
                    itemView.findViewById(
                            R.id.tvSavedJobCategory
                    );

            tvLocation =
                    itemView.findViewById(
                            R.id.tvSavedJobLocation
                    );

            tvJobType =
                    itemView.findViewById(
                            R.id.tvSavedJobType
                    );

            tvSalary =
                    itemView.findViewById(
                            R.id.tvSavedJobSalary
                    );

            btnViewJob =
                    itemView.findViewById(
                            R.id.btnSavedViewJob
                    );

            btnRemoveJob =
                    itemView.findViewById(
                            R.id.btnRemoveSavedJob
                    );
        }
    }
}