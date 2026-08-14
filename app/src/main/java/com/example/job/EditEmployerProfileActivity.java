package com.example.job;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditEmployerProfileActivity extends BaseActivity {

    private EditText etCompanyName;
    private EditText etCompanyDescription;
    private EditText etCompanySize;
    private EditText etCompanyType;
    private EditText etContactPerson;
    private EditText etIndustry;
    private EditText etNumberOfEmployees;
    private EditText etHiringPreferences;
    private EditText etCountry;
    private EditText etCity;
    private EditText etPhone;
    private EditText etWebsite;
    private EditText etLinkedIn;

    private Button btnSaveChanges;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_employer_profile);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();

        loadProfile();

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void initializeViews() {

        etCompanyName =
                findViewById(R.id.etCompanyName);

        etCompanyDescription =
                findViewById(R.id.etCompanyDescription);

        etCompanySize =
                findViewById(R.id.etCompanySize);

        etCompanyType =
                findViewById(R.id.etCompanyType);

        etContactPerson =
                findViewById(R.id.etContactPerson);

        etIndustry =
                findViewById(R.id.etIndustry);

        etNumberOfEmployees =
                findViewById(R.id.etNumberOfEmployees);

        etHiringPreferences =
                findViewById(R.id.etHiringPreferences);

        etCountry =
                findViewById(R.id.etCountry);

        etCity =
                findViewById(R.id.etCity);

        etPhone =
                findViewById(R.id.etPhone);

        etWebsite =
                findViewById(R.id.etWebsite);

        etLinkedIn =
                findViewById(R.id.etLinkedIn);

        btnSaveChanges =
                findViewById(R.id.btnSaveChanges);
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

                    etCompanyName.setText(
                            documentSnapshot.getString(
                                    "companyName"
                            )
                    );

                    etCompanyDescription.setText(
                            documentSnapshot.getString(
                                    "companyDescription"
                            )
                    );

                    etCompanySize.setText(
                            documentSnapshot.getString(
                                    "companySize"
                            )
                    );

                    etCompanyType.setText(
                            documentSnapshot.getString(
                                    "companyType"
                            )
                    );

                    etContactPerson.setText(
                            documentSnapshot.getString(
                                    "contactPerson"
                            )
                    );

                    etIndustry.setText(
                            documentSnapshot.getString(
                                    "industry"
                            )
                    );

                    etNumberOfEmployees.setText(
                            documentSnapshot.getString(
                                    "numberOfEmployees"
                            )
                    );

                    etHiringPreferences.setText(
                            documentSnapshot.getString(
                                    "hiringPreferences"
                            )
                    );

                    etCountry.setText(
                            documentSnapshot.getString(
                                    "country"
                            )
                    );

                    etCity.setText(
                            documentSnapshot.getString(
                                    "city"
                            )
                    );

                    etPhone.setText(
                            documentSnapshot.getString(
                                    "phone"
                            )
                    );

                    etWebsite.setText(
                            documentSnapshot.getString(
                                    "website"
                            )
                    );

                    etLinkedIn.setText(
                            documentSnapshot.getString(
                                    "linkedin"
                            )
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

        String uid =
                auth.getCurrentUser().getUid();

        Map<String, Object> updates =
                new HashMap<>();

        updates.put(
                "companyName",
                etCompanyName.getText().toString().trim()
        );

        updates.put(
                "companyDescription",
                etCompanyDescription.getText().toString().trim()
        );

        updates.put(
                "companySize",
                etCompanySize.getText().toString().trim()
        );

        updates.put(
                "companyType",
                etCompanyType.getText().toString().trim()
        );

        updates.put(
                "contactPerson",
                etContactPerson.getText().toString().trim()
        );

        updates.put(
                "industry",
                etIndustry.getText().toString().trim()
        );

        updates.put(
                "numberOfEmployees",
                etNumberOfEmployees.getText().toString().trim()
        );

        updates.put(
                "hiringPreferences",
                etHiringPreferences.getText().toString().trim()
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
                "phone",
                etPhone.getText().toString().trim()
        );

        updates.put(
                "website",
                etWebsite.getText().toString().trim()
        );

        updates.put(
                "linkedin",
                etLinkedIn.getText().toString().trim()
        );

        db.collection("users")
                .document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Company profile updated successfully",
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