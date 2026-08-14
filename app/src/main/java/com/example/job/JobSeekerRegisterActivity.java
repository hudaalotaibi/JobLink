package com.example.job;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class JobSeekerRegisterActivity extends BaseActivity {

    private EditText etFullName, etEmail, etPhone, etPassword;
    private EditText etJobTitle, etSpecialization, etSkills;
    private EditText etExperience, etExpectedSalary, etCareerLevel;
    private EditText etEducationLevel, etFieldOfStudy, etUniversity;
    private EditText etGraduationYear;
    private EditText etCity, etCountry;
    private EditText etBio, etLinkedIn, etGitHub, etPortfolio;
    private EditText etJobType, etPreferredLocation;

    private Button btnRegister;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_seeker_register);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        btnRegister.setOnClickListener(v -> registerJobSeeker());
    }

    private void initializeViews() {

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);

        etJobTitle = findViewById(R.id.etJobTitle);
        etSpecialization = findViewById(R.id.etSpecialization);
        etSkills = findViewById(R.id.etSkills);
        etExperience = findViewById(R.id.etExperience);
        etExpectedSalary = findViewById(R.id.etExpectedSalary);
        etCareerLevel = findViewById(R.id.etCareerLevel);

        etEducationLevel = findViewById(R.id.etEducationLevel);
        etFieldOfStudy = findViewById(R.id.etFieldOfStudy);
        etUniversity = findViewById(R.id.etUniversity);
        etGraduationYear = findViewById(R.id.etGraduationYear);

        etCity = findViewById(R.id.etCity);
        etCountry = findViewById(R.id.etCountry);

        etBio = findViewById(R.id.etBio);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etGitHub = findViewById(R.id.etGitHub);
        etPortfolio = findViewById(R.id.etPortfolio);

        etJobType = findViewById(R.id.etJobType);
        etPreferredLocation = findViewById(R.id.etPreferredLocation);

        btnRegister = findViewById(R.id.btnRegister);
    }

    private void registerJobSeeker() {
        Toast.makeText(
                this,
                "Register button works",
                Toast.LENGTH_SHORT
        ).show();
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Enter your full name");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter your email");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Enter your phone number");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter your password");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        btnRegister.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) {
                            btnRegister.setEnabled(true);
                            Toast.makeText(
                                    this,
                                    "Registration failed",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        String uid = user.getUid();

                        Map<String, Object> userData = new HashMap<>();

                        userData.put("role", "job_seeker");

                        userData.put("fullName", fullName);
                        userData.put("email", email);
                        userData.put("phone", phone);

                        userData.put(
                                "jobTitle",
                                etJobTitle.getText().toString().trim()
                        );

                        userData.put(
                                "specialization",
                                etSpecialization.getText().toString().trim()
                        );

                        userData.put(
                                "skills",
                                etSkills.getText().toString().trim()
                        );

                        userData.put(
                                "experience",
                                etExperience.getText().toString().trim()
                        );

                        userData.put(
                                "expectedSalary",
                                etExpectedSalary.getText().toString().trim()
                        );

                        userData.put(
                                "careerLevel",
                                etCareerLevel.getText().toString().trim()
                        );

                        userData.put(
                                "educationLevel",
                                etEducationLevel.getText().toString().trim()
                        );

                        userData.put(
                                "fieldOfStudy",
                                etFieldOfStudy.getText().toString().trim()
                        );

                        userData.put(
                                "university",
                                etUniversity.getText().toString().trim()
                        );

                        userData.put(
                                "graduationYear",
                                etGraduationYear.getText().toString().trim()
                        );

                        userData.put(
                                "city",
                                etCity.getText().toString().trim()
                        );

                        userData.put(
                                "country",
                                etCountry.getText().toString().trim()
                        );

                        userData.put(
                                "bio",
                                etBio.getText().toString().trim()
                        );

                        userData.put(
                                "linkedin",
                                etLinkedIn.getText().toString().trim()
                        );

                        userData.put(
                                "github",
                                etGitHub.getText().toString().trim()
                        );

                        userData.put(
                                "portfolio",
                                etPortfolio.getText().toString().trim()
                        );

                        userData.put(
                                "jobType",
                                etJobType.getText().toString().trim()
                        );

                        userData.put(
                                "preferredLocation",
                                etPreferredLocation.getText().toString().trim()
                        );

                        db.collection("users")
                                .document(uid)
                                .set(userData)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            this,
                                            "Account created successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    finish();

                                })
                                .addOnFailureListener(e -> {

                                    btnRegister.setEnabled(true);

                                    Toast.makeText(
                                            this,
                                            "Failed to save profile: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });

                    } else {

                        btnRegister.setEnabled(true);

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        Toast.makeText(
                                this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}