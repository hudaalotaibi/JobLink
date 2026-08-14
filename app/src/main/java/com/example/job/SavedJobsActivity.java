package com.example.job;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SavedJobsActivity extends BaseActivity {

    private RecyclerView recyclerSavedJobs;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<Map<String, Object>> savedJobList;

    private SavedJobAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_saved_jobs
        );

        setupToolbar(true);

        recyclerSavedJobs =
                findViewById(
                        R.id.recyclerSavedJobs
                );

        recyclerSavedJobs.setLayoutManager(
                new LinearLayoutManager(this)
        );

        savedJobList = new ArrayList<>();

        adapter = new SavedJobAdapter(
                this,
                savedJobList
        );

        recyclerSavedJobs.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadSavedJobs();
    }

    private void loadSavedJobs() {

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String jobSeekerId =
                auth.getCurrentUser().getUid();

        db.collection("savedJobs")
                .whereEqualTo(
                        "jobSeekerId",
                        jobSeekerId
                )
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    savedJobList.clear();

                    for (QueryDocumentSnapshot document :
                            querySnapshot) {

                        Map<String, Object> savedJob =
                                new HashMap<>(
                                        document.getData()
                                );

                        String jobId =
                                String.valueOf(
                                        savedJob.get("jobId")
                                );

                        loadJobData(
                                savedJob,
                                jobId
                        );
                    }

                    if (querySnapshot.isEmpty()) {

                        adapter.notifyDataSetChanged();

                        Toast.makeText(
                                this,
                                "No saved jobs",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load saved jobs: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void loadJobData(
            Map<String, Object> savedJob,
            String jobId) {

        db.collection("jobs")
                .document(jobId)
                .get()
                .addOnSuccessListener(jobDocument -> {

                    if (jobDocument.exists()) {

                        savedJob.put(
                                "jobTitle",
                                jobDocument.getString("jobTitle")
                        );

                        savedJob.put(
                                "category",
                                jobDocument.getString("category")
                        );

                        savedJob.put(
                                "location",
                                jobDocument.getString("location")
                        );

                        savedJob.put(
                                "jobType",
                                jobDocument.getString("jobType")
                        );

                        savedJob.put(
                                "employerId",
                                jobDocument.getString("employerId")
                        );

                        savedJob.put(
                                "salary",
                                jobDocument.getString("salary")
                        );

                        String employerId =
                                jobDocument.getString("employerId");

                        if (employerId != null &&
                                !employerId.isEmpty()) {

                            db.collection("users")
                                    .document(employerId)
                                    .get()
                                    .addOnSuccessListener(userDocument -> {

                                        String companyName = "N/A";

                                        if (userDocument.exists()) {

                                            String name =
                                                    userDocument.getString("companyName");

                                            if (name != null &&
                                                    !name.isEmpty()) {

                                                companyName = name;
                                            }
                                        }

                                        savedJob.put(
                                                "companyName",
                                                companyName
                                        );

                                        savedJobList.add(savedJob);
                                        adapter.notifyDataSetChanged();
                                    })
                                    .addOnFailureListener(e -> {

                                        savedJob.put(
                                                "companyName",
                                                "N/A"
                                        );

                                        savedJobList.add(savedJob);
                                        adapter.notifyDataSetChanged();
                                    });

                        } else {

                            savedJob.put(
                                    "companyName",
                                    "N/A"
                            );

                            savedJobList.add(savedJob);
                            adapter.notifyDataSetChanged();
                        }

                    } else {

                        // الوظيفة انحذفت، نحذف سجل الحفظ
                        db.collection("savedJobs")
                                .document(
                                        savedJob.get("jobSeekerId")
                                                + "_"
                                                + jobId
                                )
                                .delete();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load job: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }}