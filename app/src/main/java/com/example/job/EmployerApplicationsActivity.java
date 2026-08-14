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

public class EmployerApplicationsActivity extends BaseActivity {

    private RecyclerView recyclerApplications;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<Map<String, Object>> applicationList;

    private EmployerApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_employer_applications
        );

        setupToolbar(true);

        recyclerApplications =
                findViewById(
                        R.id.recyclerApplications
                );

        recyclerApplications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        applicationList = new ArrayList<>();

        adapter = new EmployerApplicationAdapter(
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

        String employerId =
                auth.getCurrentUser().getUid();

        db.collection("applications")
                .whereEqualTo(
                        "employerId",
                        employerId
                )
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    applicationList.clear();

                    for (QueryDocumentSnapshot document :
                            querySnapshot) {

                        Map<String, Object> application =
                                new HashMap<>(
                                        document.getData()
                                );

                        application.put(
                                "applicationId",
                                document.getId()
                        );

                        loadApplicantData(application);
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

    private void loadApplicantData(
            Map<String, Object> application) {

        String jobSeekerId =
                String.valueOf(
                        application.get("jobSeekerId")
                );

        String jobId =
                String.valueOf(
                        application.get("jobId")
                );

        db.collection("users")
                .document(jobSeekerId)
                .get()
                .addOnSuccessListener(userDocument -> {

                    if (userDocument.exists()) {

                        application.put(
                                "applicantName",
                                userDocument.getString(
                                        "fullName"
                                )
                        );

                        application.put(
                                "email",
                                userDocument.getString(
                                        "email"
                                )
                        );

                        application.put(
                                "phone",
                                userDocument.getString(
                                        "phone"
                                )
                        );

                        application.put(
                                "skills",
                                userDocument.getString(
                                        "skills"
                                )
                        );
                    }

                    loadJobData(application, jobId);
                });
    }

    private void loadJobData(
            Map<String, Object> application,
            String jobId) {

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

                    } else {

                        application.put(
                                "jobTitle",
                                "Job no longer available"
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

                    applicationList.add(
                            application
                    );

                    adapter.notifyDataSetChanged();
                });
    }
}