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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> jobList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    public JobAdapter(Context context, List<Map<String, Object>> jobList) {
        this.context = context;
        this.jobList = jobList;

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_job, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Map<String, Object> job = jobList.get(position);

        holder.tvJobTitle.setText(
                String.valueOf(job.get("jobTitle"))
        );
        holder.tvCompanyName.setText(
                "Company: Loading..."
        );
        String employerId =
                String.valueOf(job.get("employerId"));

        db.collection("users")
                .document(employerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        String companyName =
                                documentSnapshot.getString("companyName");

                        if (companyName != null &&
                                !companyName.isEmpty()) {

                            holder.tvCompanyName.setText(
                                    "Company: " + companyName
                            );

                        } else {

                            holder.tvCompanyName.setText(
                                    "Company: N/A"
                            );
                        }

                    } else {

                        holder.tvCompanyName.setText(
                                "Company: N/A"
                        );
                    }
                })
                .addOnFailureListener(e -> {

                    holder.tvCompanyName.setText(
                            "Company: N/A"
                    );
                });
        holder.tvCategory.setText(
                String.valueOf(job.get("category"))
        );

        holder.tvLocation.setText(
                String.valueOf(job.get("location"))
        );

        holder.tvJobType.setText(
                String.valueOf(job.get("jobType"))
        );

        holder.tvSalary.setText(
                "Salary: " + String.valueOf(job.get("salary"))
        );

        holder.btnViewJob.setOnClickListener(v -> {

            String jobId = String.valueOf(job.get("jobId"));

            Intent intent = new Intent(
                    context,
                    JobDetailsActivity.class
            );

            intent.putExtra("jobId", jobId);

            context.startActivity(intent);
        });
        holder.btnSaveJob.setOnClickListener(v -> {

            if (auth.getCurrentUser() == null) {

                Toast.makeText(
                        context,
                        "Please login first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }


            String jobId =
                    String.valueOf(
                            job.get("jobId")
                    );

            String jobSeekerId =
                    auth.getCurrentUser().getUid();

            Map<String, Object> savedJob =
                    new HashMap<>();

            savedJob.put(
                    "jobId",
                    jobId
            );

            savedJob.put(
                    "jobSeekerId",
                    jobSeekerId
            );

            savedJob.put(
                    "savedAt",
                    System.currentTimeMillis()
            );

            db.collection("savedJobs")
                    .document(
                            jobSeekerId + "_" + jobId
                    )
                    .set(savedJob)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(
                                context,
                                "Job saved successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(
                                context,
                                "Failed to save job: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvJobTitle;
        TextView tvCompanyName;
        TextView tvCategory;
        TextView tvLocation;
        TextView tvJobType;
        TextView tvSalary;
        Button btnViewJob, btnSaveJob;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvCompanyName =
                    itemView.findViewById(R.id.tvCompanyName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvJobType = itemView.findViewById(R.id.tvJobType);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            btnViewJob = itemView.findViewById(R.id.btnViewJob);
            btnSaveJob = itemView.findViewById(R.id.btnSaveJob);

        }
    }
}