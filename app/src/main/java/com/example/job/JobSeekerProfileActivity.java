package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class JobSeekerProfileActivity extends BaseActivity {

    private TextView tvFullName;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvJobTitle;
    private TextView tvSpecialization;
    private TextView tvSkills;
    private TextView tvExperience;
    private TextView tvEducation;
    private TextView tvUniversity;
    private TextView tvBio;
    private TextView tvLinkedIn;
    private TextView tvGitHub;
    private TextView tvPortfolio;
    private TextView tvCareerLevel;
    private TextView tvCity;
    private TextView tvCountry;
    private TextView tvExpectedSalary;
    private TextView tvFieldOfStudy;
    private TextView tvGraduationYear;
    private TextView tvJobType;
    private TextView tvPreferredLocation;
    private Button btnEditProfile;
    private Button btnLogout;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_seeker_profile);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        loadProfile();
        btnEditProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    JobSeekerProfileActivity.this,
                    EditJobSeekerProfileActivity.class
            );

            startActivity(intent);
        });
        btnLogout.setOnClickListener(v -> logout());
    }

    private void initializeViews() {

        tvFullName = findViewById(R.id.tvFullName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvJobTitle = findViewById(R.id.tvJobTitle);
        tvSpecialization = findViewById(R.id.tvSpecialization);
        tvSkills = findViewById(R.id.tvSkills);
        tvExperience = findViewById(R.id.tvExperience);
        tvEducation = findViewById(R.id.tvEducation);
        tvUniversity = findViewById(R.id.tvUniversity);
        tvBio = findViewById(R.id.tvBio);
        tvLinkedIn = findViewById(R.id.tvLinkedIn);
        tvGitHub = findViewById(R.id.tvGitHub);
        tvPortfolio = findViewById(R.id.tvPortfolio);
        tvCareerLevel = findViewById(R.id.tvCareerLevel);
        tvCity = findViewById(R.id.tvCity);
        tvCountry = findViewById(R.id.tvCountry);
        tvExpectedSalary = findViewById(R.id.tvExpectedSalary);
        tvFieldOfStudy = findViewById(R.id.tvFieldOfStudy);
        tvGraduationYear = findViewById(R.id.tvGraduationYear);
        tvJobType = findViewById(R.id.tvJobType);
        tvPreferredLocation = findViewById(R.id.tvPreferredLocation);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadProfile() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {
                        return;
                    }

                    tvFullName.setText(
                            "Name: " +
                                    documentSnapshot.getString("fullName")
                    );

                    tvEmail.setText(
                            "Email: " +
                                    documentSnapshot.getString("email")
                    );

                    tvPhone.setText(
                            "Phone: " +
                                    documentSnapshot.getString("phone")
                    );

                    tvJobTitle.setText(
                            "Job Title: " +
                                    documentSnapshot.getString("jobTitle")
                    );

                    tvSpecialization.setText(
                            "Specialization: " +
                                    documentSnapshot.getString("specialization")
                    );

                    tvSkills.setText(
                            "Skills: " +
                                    documentSnapshot.getString("skills")
                    );

                    tvExperience.setText(
                            "Experience: " +
                                    documentSnapshot.getString("experience")
                    );

                    tvEducation.setText(
                            "Education: " +
                                    documentSnapshot.getString("educationLevel")
                    );

                    tvUniversity.setText(
                            "University: " +
                                    documentSnapshot.getString("university")
                    );

                    tvBio.setText(
                            "Bio: " +
                                    documentSnapshot.getString("bio")
                    );

                    tvLinkedIn.setText(
                            "LinkedIn: " +
                                    documentSnapshot.getString("linkedin")
                    );

                    tvGitHub.setText(
                            "GitHub: " +
                                    documentSnapshot.getString("github")
                    );
                    tvCareerLevel.setText(
                            "Career Level: " +
                                    documentSnapshot.getString("careerLevel")
                    );

                    tvCity.setText(
                            "City: " +
                                    documentSnapshot.getString("city")
                    );

                    tvCountry.setText(
                            "Country: " +
                                    documentSnapshot.getString("country")
                    );

                    tvExpectedSalary.setText(
                            "Expected Salary: " +
                                    documentSnapshot.getString("expectedSalary")
                    );

                    tvFieldOfStudy.setText(
                            "Field of Study: " +
                                    documentSnapshot.getString("fieldOfStudy")
                    );

                    tvGraduationYear.setText(
                            "Graduation Year: " +
                                    documentSnapshot.getString("graduationYear")
                    );

                    tvJobType.setText(
                            "Job Type: " +
                                    documentSnapshot.getString("jobType")
                    );

                    tvPreferredLocation.setText(
                            "Preferred Location: " +
                                    documentSnapshot.getString("preferredLocation")
                    );
                    tvPortfolio.setText(
                            "Portfolio: " +
                                    documentSnapshot.getString("portfolio")
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load profile: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void logout() {

        auth.signOut();

        Intent intent = new Intent(
                JobSeekerProfileActivity.this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
}