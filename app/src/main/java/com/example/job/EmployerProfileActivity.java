package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class EmployerProfileActivity extends BaseActivity {

    private TextView tvCompanyName;
    private TextView tvCompanyDescription;
    private TextView tvCompanySize;
    private TextView tvCompanyType;
    private TextView tvContactPerson;
    private TextView tvCountry;
    private TextView tvCity;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvIndustry;
    private TextView tvHiringPreferences;
    private TextView tvNumberOfEmployees;
    private TextView tvLinkedIn;
    private TextView tvWebsite;

    private Button btnEditProfile;
    private Button btnLogout;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_employer_profile);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        loadProfile();
        btnEditProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EmployerProfileActivity.this,
                    EditEmployerProfileActivity.class
            );

            startActivity(intent);
        });
        btnLogout.setOnClickListener(v -> logout());
    }

    private void initializeViews() {

        tvCompanyName =
                findViewById(R.id.tvCompanyName);

        tvCompanyDescription =
                findViewById(R.id.tvCompanyDescription);

        tvCompanySize =
                findViewById(R.id.tvCompanySize);

        tvCompanyType =
                findViewById(R.id.tvCompanyType);

        tvContactPerson =
                findViewById(R.id.tvContactPerson);

        tvCountry =
                findViewById(R.id.tvCountry);

        tvCity =
                findViewById(R.id.tvCity);

        tvEmail =
                findViewById(R.id.tvEmail);

        tvPhone =
                findViewById(R.id.tvPhone);

        tvIndustry =
                findViewById(R.id.tvIndustry);

        tvHiringPreferences =
                findViewById(R.id.tvHiringPreferences);

        tvNumberOfEmployees =
                findViewById(R.id.tvNumberOfEmployees);

        tvLinkedIn =
                findViewById(R.id.tvLinkedIn);

        tvWebsite =
                findViewById(R.id.tvWebsite);

        btnEditProfile =
                findViewById(R.id.btnEditProfile);

        btnLogout =
                findViewById(R.id.btnLogout);
    }

    private void loadProfile() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid =
                auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {
                        return;
                    }

                    tvCompanyName.setText(
                            "Company Name: " +
                                    documentSnapshot.getString(
                                            "companyName"
                                    )
                    );

                    tvCompanyDescription.setText(
                            "Company Description: " +
                                    documentSnapshot.getString(
                                            "companyDescription"
                                    )
                    );

                    tvCompanySize.setText(
                            "Company Size: " +
                                    documentSnapshot.getString(
                                            "companySize"
                                    )
                    );

                    tvCompanyType.setText(
                            "Company Type: " +
                                    documentSnapshot.getString(
                                            "companyType"
                                    )
                    );

                    tvContactPerson.setText(
                            "Contact Person: " +
                                    documentSnapshot.getString(
                                            "contactPerson"
                                    )
                    );

                    tvCountry.setText(
                            "Country: " +
                                    documentSnapshot.getString(
                                            "country"
                                    )
                    );

                    tvCity.setText(
                            "City: " +
                                    documentSnapshot.getString(
                                            "city"
                                    )
                    );

                    tvEmail.setText(
                            "Email: " +
                                    documentSnapshot.getString(
                                            "email"
                                    )
                    );

                    tvPhone.setText(
                            "Phone: " +
                                    documentSnapshot.getString(
                                            "phone"
                                    )
                    );

                    tvIndustry.setText(
                            "Industry: " +
                                    documentSnapshot.getString(
                                            "industry"
                                    )
                    );

                    tvHiringPreferences.setText(
                            "Hiring Preferences: " +
                                    documentSnapshot.getString(
                                            "hiringPreferences"
                                    )
                    );

                    tvNumberOfEmployees.setText(
                            "Number of Employees: " +
                                    documentSnapshot.getString(
                                            "numberOfEmployees"
                                    )
                    );

                    tvLinkedIn.setText(
                            "LinkedIn: " +
                                    documentSnapshot.getString(
                                            "linkedin"
                                    )
                    );

                    tvWebsite.setText(
                            "Website: " +
                                    documentSnapshot.getString(
                                            "website"
                                    )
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
                EmployerProfileActivity.this,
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