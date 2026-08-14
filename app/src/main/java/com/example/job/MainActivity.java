package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends BaseActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();

        // Check if user is already logged in
        if (currentUser != null) {

            checkUserRole(currentUser.getUid());

        } else {

            // No user logged in → show login selection
            showLoginSelection();
        }
    }

    private void showLoginSelection() {

        setContentView(R.layout.activity_main);
        setupToolbar(false);

        Button btnJobSeeker = findViewById(R.id.btnJobSeeker);
        Button btnEmployer = findViewById(R.id.btnEmployer);

        btnJobSeeker.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    JobSeekerLoginActivity.class
            );

            startActivity(intent);
        });

        btnEmployer.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    EmployerLoginActivity.class
            );

            startActivity(intent);
        });
    }

    private void checkUserRole(String uid) {

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        auth.signOut();
                        showLoginSelection();
                        return;
                    }

                    String role = documentSnapshot.getString("role");

                    if ("job_seeker".equals(role)) {

                        Intent intent = new Intent(
                                MainActivity.this,
                                JobListActivity.class
                        );

                        startActivity(intent);
                        finish();

                    } else if ("employer".equals(role)) {

                        Intent intent = new Intent(
                                MainActivity.this,
                                EmployerHomeActivity.class
                        );

                        startActivity(intent);
                        finish();

                    } else {

                        auth.signOut();
                        showLoginSelection();
                    }
                })
                .addOnFailureListener(e -> {

                    auth.signOut();
                    showLoginSelection();
                });
    }
}