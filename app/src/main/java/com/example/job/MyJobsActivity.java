package com.example.job;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MyJobsActivity extends BaseActivity {

    private RecyclerView recyclerViewMyJobs;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private List<Map<String, Object>> jobList;

    private MyJobsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_my_jobs);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        recyclerViewMyJobs =
                findViewById(R.id.recyclerViewMyJobs);

        jobList = new ArrayList<>();

        recyclerViewMyJobs.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new MyJobsAdapter(
                this,
                jobList
        );

        recyclerViewMyJobs.setAdapter(adapter);

        loadMyJobs();
    }

    private void loadMyJobs() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String employerId =
                auth.getCurrentUser().getUid();
        db.collection("jobs")
                .whereEqualTo("employerId", employerId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    jobList.clear();

                    for (var document :
                            queryDocumentSnapshots.getDocuments()) {

                        Map<String, Object> job =
                                document.getData();

                        job.put(
                                "documentId",
                                document.getId()
                        );

                        jobList.add(job);
                    }

                    adapter.notifyDataSetChanged();

                    if (jobList.isEmpty()) {

                        Toast.makeText(
                                this,
                                "You have not posted any jobs yet",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load jobs: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}