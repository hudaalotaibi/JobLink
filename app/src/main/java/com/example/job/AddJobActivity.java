package com.example.job;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddJobActivity extends BaseActivity {

    private EditText etJobTitle;
    private EditText etCategory;
    private EditText etDescription;
    private EditText etRequirements;
    private EditText etLocation;
    private EditText etJobType;
    private EditText etSalary;
    private EditText etExperience;
    private EditText etEducation;
    private EditText etSkills;

    private Button btnPostJob;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_job);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        btnPostJob.setOnClickListener(v -> postJob());
    }

    private void initializeViews() {

        etJobTitle = findViewById(R.id.etJobTitle);
        etCategory = findViewById(R.id.etCategory);
        etDescription = findViewById(R.id.etDescription);
        etRequirements = findViewById(R.id.etRequirements);
        etLocation = findViewById(R.id.etLocation);
        etJobType = findViewById(R.id.etJobType);
        etSalary = findViewById(R.id.etSalary);
        etExperience = findViewById(R.id.etExperience);
        etEducation = findViewById(R.id.etEducation);
        etSkills = findViewById(R.id.etSkills);

        btnPostJob = findViewById(R.id.btnPostJob);
    }

    private void postJob() {

        String jobTitle = etJobTitle.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String requirements = etRequirements.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String jobType = etJobType.getText().toString().trim();
        String salary = etSalary.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String education = etEducation.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();

        if (TextUtils.isEmpty(jobTitle)) {
            etJobTitle.setError("Enter job title");
            return;
        }

        if (TextUtils.isEmpty(category)) {
            etCategory.setError("Enter job category");
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Enter job description");
            return;
        }

        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Enter location");
            return;
        }

        if (auth.getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnPostJob.setEnabled(false);

        String employerId = auth.getCurrentUser().getUid();

        Map<String, Object> job = new HashMap<>();

        job.put("employerId", employerId);
        job.put("jobTitle", jobTitle);
        job.put("category", category);
        job.put("description", description);
        job.put("requirements", requirements);
        job.put("location", location);
        job.put("jobType", jobType);
        job.put("salary", salary);
        job.put("experience", experience);
        job.put("education", education);
        job.put("skills", skills);
        job.put("status", "active");
        job.put("createdAt", System.currentTimeMillis());

        db.collection("jobs")
                .add(job)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            this,
                            "Job posted successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();

                })
                .addOnFailureListener(e -> {

                    btnPostJob.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Failed to post job: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}