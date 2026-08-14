package com.example.job;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditJobSeekerProfileActivity extends BaseActivity {

    private EditText etFullName;
    private EditText etPhone;
    private EditText etJobTitle;
    private EditText etSpecialization;
    private EditText etSkills;
    private EditText etExperience;
    private EditText etCareerLevel;
    private EditText etJobType;
    private EditText etEducationLevel;
    private EditText etFieldOfStudy;
    private EditText etUniversity;
    private EditText etGraduationYear;
    private EditText etCountry;
    private EditText etCity;
    private EditText etPreferredLocation;
    private EditText etExpectedSalary;
    private EditText etBio;
    private EditText etLinkedIn;
    private EditText etGitHub;
    private EditText etPortfolio;

    private Button btnSaveChanges;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_job_seeker_profile);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        loadProfile();

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void initializeViews() {

        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etJobTitle = findViewById(R.id.etJobTitle);
        etSpecialization = findViewById(R.id.etSpecialization);
        etSkills = findViewById(R.id.etSkills);
        etExperience = findViewById(R.id.etExperience);
        etCareerLevel = findViewById(R.id.etCareerLevel);
        etJobType = findViewById(R.id.etJobType);
        etEducationLevel = findViewById(R.id.etEducationLevel);
        etFieldOfStudy = findViewById(R.id.etFieldOfStudy);
        etUniversity = findViewById(R.id.etUniversity);
        etGraduationYear = findViewById(R.id.etGraduationYear);
        etCountry = findViewById(R.id.etCountry);
        etCity = findViewById(R.id.etCity);
        etPreferredLocation = findViewById(R.id.etPreferredLocation);
        etExpectedSalary = findViewById(R.id.etExpectedSalary);
        etBio = findViewById(R.id.etBio);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etGitHub = findViewById(R.id.etGitHub);
        etPortfolio = findViewById(R.id.etPortfolio);

        btnSaveChanges = findViewById(R.id.btnSaveChanges);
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

                    etFullName.setText(
                            documentSnapshot.getString("fullName")
                    );

                    etPhone.setText(
                            documentSnapshot.getString("phone")
                    );

                    etJobTitle.setText(
                            documentSnapshot.getString("jobTitle")
                    );

                    etSpecialization.setText(
                            documentSnapshot.getString("specialization")
                    );

                    etSkills.setText(
                            documentSnapshot.getString("skills")
                    );

                    etExperience.setText(
                            documentSnapshot.getString("experience")
                    );

                    etCareerLevel.setText(
                            documentSnapshot.getString("careerLevel")
                    );

                    etJobType.setText(
                            documentSnapshot.getString("jobType")
                    );

                    etEducationLevel.setText(
                            documentSnapshot.getString("educationLevel")
                    );

                    etFieldOfStudy.setText(
                            documentSnapshot.getString("fieldOfStudy")
                    );

                    etUniversity.setText(
                            documentSnapshot.getString("university")
                    );

                    etGraduationYear.setText(
                            documentSnapshot.getString("graduationYear")
                    );

                    etCountry.setText(
                            documentSnapshot.getString("country")
                    );

                    etCity.setText(
                            documentSnapshot.getString("city")
                    );

                    etPreferredLocation.setText(
                            documentSnapshot.getString("preferredLocation")
                    );

                    etExpectedSalary.setText(
                            documentSnapshot.getString("expectedSalary")
                    );

                    etBio.setText(
                            documentSnapshot.getString("bio")
                    );

                    etLinkedIn.setText(
                            documentSnapshot.getString("linkedin")
                    );

                    etGitHub.setText(
                            documentSnapshot.getString("github")
                    );

                    etPortfolio.setText(
                            documentSnapshot.getString("portfolio")
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load profile",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    private void saveChanges() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();

        updates.put(
                "fullName",
                etFullName.getText().toString().trim()
        );

        updates.put(
                "phone",
                etPhone.getText().toString().trim()
        );

        updates.put(
                "jobTitle",
                etJobTitle.getText().toString().trim()
        );

        updates.put(
                "specialization",
                etSpecialization.getText().toString().trim()
        );

        updates.put(
                "skills",
                etSkills.getText().toString().trim()
        );

        updates.put(
                "experience",
                etExperience.getText().toString().trim()
        );

        updates.put(
                "careerLevel",
                etCareerLevel.getText().toString().trim()
        );

        updates.put(
                "jobType",
                etJobType.getText().toString().trim()
        );

        updates.put(
                "educationLevel",
                etEducationLevel.getText().toString().trim()
        );

        updates.put(
                "fieldOfStudy",
                etFieldOfStudy.getText().toString().trim()
        );

        updates.put(
                "university",
                etUniversity.getText().toString().trim()
        );

        updates.put(
                "graduationYear",
                etGraduationYear.getText().toString().trim()
        );

        updates.put(
                "country",
                etCountry.getText().toString().trim()
        );

        updates.put(
                "city",
                etCity.getText().toString().trim()
        );

        updates.put(
                "preferredLocation",
                etPreferredLocation.getText().toString().trim()
        );

        updates.put(
                "expectedSalary",
                etExpectedSalary.getText().toString().trim()
        );

        updates.put(
                "bio",
                etBio.getText().toString().trim()
        );

        updates.put(
                "linkedin",
                etLinkedIn.getText().toString().trim()
        );

        updates.put(
                "github",
                etGitHub.getText().toString().trim()
        );

        updates.put(
                "portfolio",
                etPortfolio.getText().toString().trim()
        );

        db.collection("users")
                .document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Profile updated successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to update profile: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}