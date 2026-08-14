package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import android.net.Uri;
public class JobDetailsActivity extends BaseActivity {

    private TextView tvJobTitle;
    private TextView tvCategory;
    private TextView tvLocation;
    private TextView tvJobType;
    private TextView tvSalary;
    private TextView tvExperience;
    private TextView tvEducation;
    private TextView tvSkills;
    private TextView tvDescription;
    private TextView tvRequirements;

    private Button btnApply;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String jobId;
    private String employerId;
    private TextView tvCompanyName;
    private TextView tvCompanyWebsite;
    private TextView tvCompanyLinkedIn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_details);

        setupToolbar(true);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initializeViews();

        jobId = getIntent().getStringExtra("jobId");

        if (jobId == null || jobId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Job not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        loadJob();
    }

    private void initializeViews() {

        tvJobTitle = findViewById(R.id.tvJobTitle);
        tvCategory = findViewById(R.id.tvCategory);
        tvLocation = findViewById(R.id.tvLocation);
        tvJobType = findViewById(R.id.tvJobType);
        tvSalary = findViewById(R.id.tvSalary);
        tvExperience = findViewById(R.id.tvExperience);
        tvEducation = findViewById(R.id.tvEducation);
        tvSkills = findViewById(R.id.tvSkills);
        tvDescription = findViewById(R.id.tvDescription);
        tvRequirements = findViewById(R.id.tvRequirements);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        btnApply = findViewById(R.id.btnApply);
        tvCompanyWebsite =
                findViewById(R.id.tvCompanyWebsite);

        tvCompanyLinkedIn =
                findViewById(R.id.tvCompanyLinkedIn);
        btnApply.setOnClickListener(v -> applyForJob());
    }

    private void loadJob() {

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

                    tvJobTitle.setText(
                            String.valueOf(
                                    documentSnapshot.get("jobTitle")
                            )
                    );

                    tvCategory.setText(
                            "Category: " +
                                    String.valueOf(
                                            documentSnapshot.get("category")
                                    )
                    );

                    tvLocation.setText(
                            "Location: " +
                                    String.valueOf(
                                            documentSnapshot.get("location")
                                    )
                    );

                    tvJobType.setText(
                            "Job Type: " +
                                    String.valueOf(
                                            documentSnapshot.get("jobType")
                                    )
                    );

                    tvSalary.setText(
                            "Salary: " +
                                    String.valueOf(
                                            documentSnapshot.get("salary")
                                    )
                    );

                    tvExperience.setText(
                            "Required Experience: " +
                                    String.valueOf(
                                            documentSnapshot.get("experience")
                                    )
                    );

                    tvEducation.setText(
                            "Education: " +
                                    String.valueOf(
                                            documentSnapshot.get("education")
                                    )
                    );

                    tvSkills.setText(
                            "Required Skills: " +
                                    String.valueOf(
                                            documentSnapshot.get("skills")
                                    )
                    );

                    tvDescription.setText(
                            String.valueOf(
                                    documentSnapshot.get("description")
                            )
                    );

                    tvRequirements.setText(
                            String.valueOf(
                                    documentSnapshot.get("requirements")
                            )
                    );

                    employerId =
                            String.valueOf(
                                    documentSnapshot.get("employerId")
                            );
                    loadCompanyName();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load job: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void applyForJob() {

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

        btnApply.setEnabled(false);

        Map<String, Object> application =
                new HashMap<>();

        application.put("jobId", jobId);
        application.put("jobSeekerId", jobSeekerId);
        application.put("employerId", employerId);

        application.put("status", "Pending");
        application.put(
                "appliedAt",
                System.currentTimeMillis()
        );

        db.collection("applications")
                .add(application)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            this,
                            "Application submitted successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    btnApply.setText("Applied");
                    btnApply.setEnabled(false);
                })
                .addOnFailureListener(e -> {

                    btnApply.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Failed to apply: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
    private void loadCompanyName() {

        if (employerId == null || employerId.isEmpty()) {

            tvCompanyName.setText("Company: N/A");
            tvCompanyWebsite.setText("Website: N/A");
            tvCompanyLinkedIn.setText("LinkedIn: N/A");

            return;
        }

        db.collection("users")
                .document(employerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        tvCompanyName.setText("Company: N/A");
                        tvCompanyWebsite.setText("Website: N/A");
                        tvCompanyLinkedIn.setText("LinkedIn: N/A");

                        return;
                    }

                    String companyName =
                            documentSnapshot.getString("companyName");

                    String website =
                            documentSnapshot.getString("website");

                    String linkedin =
                            documentSnapshot.getString("linkedin");


                    // Company Name

                    if (companyName != null &&
                            !companyName.isEmpty()) {

                        tvCompanyName.setText(
                                "Company: " + companyName
                        );

                    } else {

                        tvCompanyName.setText(
                                "Company: N/A"
                        );
                    }


                    // Website

                    if (website != null && !website.isEmpty()) {

                        tvCompanyWebsite.setText(
                                "Website: " + website
                        );

                        tvCompanyWebsite.setOnClickListener(v -> {

                            String url = website.trim();

                            if (!url.startsWith("http://") &&
                                    !url.startsWith("https://")) {

                                url = "https://" + url;
                            }

                            Intent intent = new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(url)
                            );

                            startActivity(intent);
                        });

                        tvCompanyWebsite.setClickable(true);

                    } else {

                        tvCompanyWebsite.setText(
                                "Website: N/A"
                        );
                    }


                    // LinkedIn

                    if (linkedin != null && !linkedin.isEmpty()) {

                        tvCompanyLinkedIn.setText(
                                "LinkedIn: " + linkedin
                        );

                        tvCompanyLinkedIn.setOnClickListener(v -> {

                            String url = linkedin.trim();

                            if (!url.startsWith("http://") &&
                                    !url.startsWith("https://")) {

                                url = "https://" + url;
                            }

                            Intent intent = new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(url)
                            );

                            startActivity(intent);
                        });

                        tvCompanyLinkedIn.setClickable(true);

                    } else {

                        tvCompanyLinkedIn.setText(
                                "LinkedIn: N/A"
                        );
                    }
                })
                .addOnFailureListener(e -> {

                    tvCompanyName.setText("Company: N/A");
                    tvCompanyWebsite.setText("Website: N/A");
                    tvCompanyLinkedIn.setText("LinkedIn: N/A");
                });
    }
}