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

public class EditJobActivity extends BaseActivity {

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

    private Button btnUpdateJob;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_job);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        jobId = getIntent().getStringExtra("jobId");

        initializeViews();

        loadJob();

        btnUpdateJob.setOnClickListener(v -> updateJob());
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

        btnUpdateJob = findViewById(R.id.btnUpdateJob);
    }

    private void loadJob() {

        if (jobId == null || jobId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Job not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        db.collection("jobs")
                .document(jobId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                this,
                                "Job not found",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                        return;
                    }

                    etJobTitle.setText(
                            documentSnapshot.getString("jobTitle")
                    );

                    etCategory.setText(
                            documentSnapshot.getString("category")
                    );

                    etDescription.setText(
                            documentSnapshot.getString("description")
                    );

                    etRequirements.setText(
                            documentSnapshot.getString("requirements")
                    );

                    etLocation.setText(
                            documentSnapshot.getString("location")
                    );

                    etJobType.setText(
                            documentSnapshot.getString("jobType")
                    );

                    etSalary.setText(
                            documentSnapshot.getString("salary")
                    );

                    etExperience.setText(
                            documentSnapshot.getString("experience")
                    );

                    etEducation.setText(
                            documentSnapshot.getString("education")
                    );

                    etSkills.setText(
                            documentSnapshot.getString("skills")
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load job: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void updateJob() {

        String jobTitle =
                etJobTitle.getText().toString().trim();

        String category =
                etCategory.getText().toString().trim();

        String description =
                etDescription.getText().toString().trim();

        String requirements =
                etRequirements.getText().toString().trim();

        String location =
                etLocation.getText().toString().trim();

        String jobType =
                etJobType.getText().toString().trim();

        String salary =
                etSalary.getText().toString().trim();

        String experience =
                etExperience.getText().toString().trim();

        String education =
                etEducation.getText().toString().trim();

        String skills =
                etSkills.getText().toString().trim();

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

        btnUpdateJob.setEnabled(false);

        Map<String, Object> updates =
                new HashMap<>();

        updates.put("jobTitle", jobTitle);
        updates.put("category", category);
        updates.put("description", description);
        updates.put("requirements", requirements);
        updates.put("location", location);
        updates.put("jobType", jobType);
        updates.put("salary", salary);
        updates.put("experience", experience);
        updates.put("education", education);
        updates.put("skills", skills);

        db.collection("jobs")
                .document(jobId)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Job updated successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    btnUpdateJob.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Failed to update job: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}