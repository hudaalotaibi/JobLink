package com.example.job;

import android.content.Context;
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

public class EmployerApplicationAdapter
        extends RecyclerView.Adapter<EmployerApplicationAdapter.ViewHolder> {

    private Context context;
    private List<Map<String, Object>> applicationList;
    private FirebaseFirestore db;

    public EmployerApplicationAdapter(
            Context context,
            List<Map<String, Object>> applicationList) {

        this.context = context;
        this.applicationList = applicationList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_employer_application,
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

        holder.tvApplicantName.setText(
                String.valueOf(
                        application.get("applicantName")
                )
        );

        holder.tvJobTitle.setText(
                "Job: " +
                        String.valueOf(
                                application.get("jobTitle")
                        )
        );

        holder.tvApplicantEmail.setText(
                "Email: " +
                        String.valueOf(
                                application.get("email")
                        )
        );

        holder.tvApplicantPhone.setText(
                "Phone: " +
                        String.valueOf(
                                application.get("phone")
                        )
        );

        holder.tvApplicantSkills.setText(
                "Skills: " +
                        String.valueOf(
                                application.get("skills")
                        )
        );

        String status =
                String.valueOf(
                        application.get("status")
                );

        holder.tvStatus.setText(
                "Status: " + status
        );

        if (status.equals("Accepted")
                || status.equals("Rejected")) {

            holder.btnAccept.setEnabled(false);
            holder.btnReject.setEnabled(false);

        } else {

            holder.btnAccept.setEnabled(true);
            holder.btnReject.setEnabled(true);
        }

        holder.btnAccept.setOnClickListener(v -> {

            updateStatus(
                    application,
                    "Accepted",
                    position
            );
        });

        holder.btnReject.setOnClickListener(v -> {

            updateStatus(
                    application,
                    "Rejected",
                    position
            );
        });
    }

    private void updateStatus(
            Map<String, Object> application,
            String newStatus,
            int position) {

        String applicationId =
                String.valueOf(
                        application.get("applicationId")
                );

        db.collection("applications")
                .document(applicationId)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {

                    application.put(
                            "status",
                            newStatus
                    );

                    notifyItemChanged(position);

                    Toast.makeText(
                            context,
                            "Application " + newStatus,
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            context,
                            "Failed to update application: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    public int getItemCount() {
        return applicationList.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvApplicantName;
        TextView tvJobTitle;
        TextView tvApplicantEmail;
        TextView tvApplicantPhone;
        TextView tvApplicantSkills;
        TextView tvStatus;

        Button btnAccept;
        Button btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvApplicantName =
                    itemView.findViewById(
                            R.id.tvApplicantName
                    );

            tvJobTitle =
                    itemView.findViewById(
                            R.id.tvJobTitle
                    );

            tvApplicantEmail =
                    itemView.findViewById(
                            R.id.tvApplicantEmail
                    );

            tvApplicantPhone =
                    itemView.findViewById(
                            R.id.tvApplicantPhone
                    );

            tvApplicantSkills =
                    itemView.findViewById(
                            R.id.tvApplicantSkills
                    );

            tvStatus =
                    itemView.findViewById(
                            R.id.tvStatus
                    );

            btnAccept =
                    itemView.findViewById(
                            R.id.btnAccept
                    );

            btnReject =
                    itemView.findViewById(
                            R.id.btnReject
                    );
        }
    }
}