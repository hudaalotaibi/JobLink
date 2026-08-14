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

public class MyApplicationsActivity extends BaseActivity {

    private RecyclerView recyclerApplications;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<Map<String, Object>> applicationList;
    private ApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_my_applications);

        setupToolbar(true);

        recyclerApplications = findViewById(R.id.recyclerApplications);

        recyclerApplications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        applicationList = new ArrayList<>();

        adapter = new ApplicationAdapter(
                this,
                applicationList
        );

        recyclerApplications.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadApplications();
    }

    private void loadApplications() {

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

        db.collection("applications")
                .whereEqualTo("jobSeekerId", jobSeekerId)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    applicationList.clear();

                    if (querySnapshot.isEmpty()) {

                        adapter.notifyDataSetChanged();
                        return;
                    }

                    for (QueryDocumentSnapshot document :
                            querySnapshot) {

                        Map<String, Object> application =
                                new HashMap<>(document.getData());

                        String jobId =
                                String.valueOf(
                                        application.get("jobId")
                                );

                        db.collection("jobs")
                                .document(jobId)
                                .get()
                                .addOnSuccessListener(jobDocument -> {

                                    if (jobDocument.exists()) {

                                        application.put(
                                                "jobTitle",
                                                jobDocument.getString(
                                                        "jobTitle"
                                                )
                                        );

                                        application.put(
                                                "location",
                                                jobDocument.getString(
                                                        "location"
                                                )
                                        );

                                    } else {

                                        application.put(
                                                "jobTitle",
                                                "Job no longer available"
                                        );

                                        application.put(
                                                "location",
                                                "N/A"
                                        );
                                    }

                                    applicationList.add(
                                            application
                                    );

                                    adapter.notifyDataSetChanged();
                                })
                                .addOnFailureListener(e -> {

                                    application.put(
                                            "jobTitle",
                                            "Job no longer available"
                                    );

                                    application.put(
                                            "location",
                                            "N/A"
                                    );

                                    applicationList.add(
                                            application
                                    );

                                    adapter.notifyDataSetChanged();
                                });
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load applications: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}