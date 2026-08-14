package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class EmployerHomeActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_home);

        setupToolbar(false);

        Button btnPostJob = findViewById(R.id.btnPostJob);

        btnPostJob.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EmployerHomeActivity.this,
                    AddJobActivity.class
            );

            startActivity(intent);
        });
        Button btnApplications =
                findViewById(R.id.btnApplications);

        btnApplications.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EmployerHomeActivity.this,
                    EmployerApplicationsActivity.class
            );

            startActivity(intent);
        });
    }
}