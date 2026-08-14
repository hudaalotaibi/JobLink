package com.example.job;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EmployerRegisterActivity extends BaseActivity {

    private EditText etCompanyName;
    private EditText etIndustry;
    private EditText etCompanySize;
    private EditText etCompanyDescription;
    private EditText etWebsite;

    private EditText etContactPerson;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etPassword;

    private EditText etCity;
    private EditText etCountry;

    private EditText etCompanyType;
    private EditText etEmployees;
    private EditText etHiringPreferences;
    private EditText etLinkedIn;

    private Button btnRegister;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_employer_register);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        btnRegister.setOnClickListener(v -> registerEmployer());
    }

    private void initializeViews() {

        etCompanyName = findViewById(R.id.etCompanyName);
        etIndustry = findViewById(R.id.etIndustry);
        etCompanySize = findViewById(R.id.etCompanySize);
        etCompanyDescription = findViewById(R.id.etCompanyDescription);
        etWebsite = findViewById(R.id.etWebsite);

        etContactPerson = findViewById(R.id.etContactPerson);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);

        etCity = findViewById(R.id.etCity);
        etCountry = findViewById(R.id.etCountry);

        etCompanyType = findViewById(R.id.etCompanyType);
        etEmployees = findViewById(R.id.etEmployees);
        etHiringPreferences = findViewById(R.id.etHiringPreferences);
        etLinkedIn = findViewById(R.id.etLinkedIn);

        btnRegister = findViewById(R.id.btnRegister);
    }

    private void registerEmployer() {

        String companyName = etCompanyName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(companyName)) {
            etCompanyName.setError("Enter company name");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Enter phone number");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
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

                        Map<String, Object> employerData = new HashMap<>();

                        employerData.put("role", "employer");

                        employerData.put(
                                "companyName",
                                companyName
                        );

                        employerData.put(
                                "email",
                                email
                        );

                        employerData.put(
                                "phone",
                                phone
                        );

                        employerData.put(
                                "industry",
                                etIndustry.getText().toString().trim()
                        );

                        employerData.put(
                                "companySize",
                                etCompanySize.getText().toString().trim()
                        );

                        employerData.put(
                                "companyDescription",
                                etCompanyDescription.getText().toString().trim()
                        );

                        employerData.put(
                                "website",
                                etWebsite.getText().toString().trim()
                        );

                        employerData.put(
                                "contactPerson",
                                etContactPerson.getText().toString().trim()
                        );

                        employerData.put(
                                "city",
                                etCity.getText().toString().trim()
                        );

                        employerData.put(
                                "country",
                                etCountry.getText().toString().trim()
                        );

                        employerData.put(
                                "companyType",
                                etCompanyType.getText().toString().trim()
                        );

                        employerData.put(
                                "numberOfEmployees",
                                etEmployees.getText().toString().trim()
                        );

                        employerData.put(
                                "hiringPreferences",
                                etHiringPreferences.getText().toString().trim()
                        );

                        employerData.put(
                                "linkedin",
                                etLinkedIn.getText().toString().trim()
                        );

                        db.collection("users")
                                .document(uid)
                                .set(employerData)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            this,
                                            "Employer account created successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    finish();

                                })
                                .addOnFailureListener(e -> {

                                    btnRegister.setEnabled(true);

                                    Toast.makeText(
                                            this,
                                            "Failed to save company profile: "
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