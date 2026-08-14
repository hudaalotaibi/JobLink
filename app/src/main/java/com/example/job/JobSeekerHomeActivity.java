package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class JobSeekerHomeActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_seeker_home);

        setupToolbar(false);

        Button btnBrowseJobs = findViewById(R.id.btnBrowseJobs);
        Button btnMyApplications = findViewById(R.id.btnMyApplications);

        btnBrowseJobs.setOnClickListener(v -> {

            Intent intent = new Intent(
                    JobSeekerHomeActivity.this,
                    JobListActivity.class
            );

            startActivity(intent);
        });

        btnMyApplications.setOnClickListener(v -> {

            // سننشئ MyApplicationsActivity بعد قليل
            Intent intent = new Intent(
                    JobSeekerHomeActivity.this,
                    MyApplicationsActivity.class
            );

            startActivity(intent);
        });
    }
}