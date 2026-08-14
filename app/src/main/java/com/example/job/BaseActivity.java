package com.example.job;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import android.app.Dialog;
import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.WindowCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class BaseActivity extends AppCompatActivity {

    SearchView searchView;
    MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
    }

    protected void setupToolbar(boolean showBackButton) {

        toolbar = findViewById(R.id.toolbar);

        if (toolbar != null) {

            setSupportActionBar(toolbar);

            if (showBackButton && getSupportActionBar() != null) {

                getSupportActionBar().setDisplayHomeAsUpEnabled(true);

            }

            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);

        searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(String query) {

                        onSearchTextChanged(query);

                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {

                        onSearchTextChanged(newText);

                        return true;
                    }
                });

        return true;
    }

    public void onSearchTextChanged(String text) {

        // سنربطه مع JobAdapter لاحقًا

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_filter) {

            showFilterDialog();

            return true;
        }
        if (item.getItemId() == R.id.action_menu) {

            showMenuDialog();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    protected void showFilterDialog() {

        // سنبنيه بعد ما ننتهي من تصميم الوظائف

    }
    protected void showMenuDialog() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                this,
                                "User profile not found",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    String role =
                            documentSnapshot.getString("role");

                    if ("job_seeker".equals(role)) {

                        showJobSeekerMenu();

                    } else if ("employer".equals(role)) {

                        showEmployerMenu();

                    } else {

                        Toast.makeText(
                                this,
                                "Unknown user role",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load user role",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
    private void showJobSeekerMenu() {

        String[] options = {
                "Sort Jobs",
                "My Profile",
                "My Applications",
                "Saved Jobs",
                "Settings",
                "Logout"
        };

        new AlertDialog.Builder(this)
                .setTitle("Menu")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        if (this instanceof JobListActivity) {

                            ((JobListActivity) this).showSortDialog();
                        }

                    } else if (which == 1) {

                        Intent intent = new Intent(
                                this,
                                JobSeekerProfileActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 2) {

                        Intent intent = new Intent(
                                this,
                                MyApplicationsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 3) {

                        Intent intent = new Intent(
                                this,
                                SavedJobsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 4) {

                        Intent intent = new Intent(
                                this,
                                SettingsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 5) {

                        logout();
                    }
                })
                .show();
    }
    private void showEmployerMenu() {

        String[] options = {
                "Sort Jobs",
                "Company Profile",
                "My Jobs",
                "Applications",
                "Settings",
                "Logout"
        };

        new AlertDialog.Builder(this)
                .setTitle("Menu")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        if (this instanceof JobListActivity) {

                            ((JobListActivity) this).showSortDialog();
                        }

                    } else if (which == 1) {

                        Intent intent = new Intent(
                                this,
                                EmployerProfileActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 2) {

                        Intent intent = new Intent(
                                this,
                                MyJobsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 3) {

                        Intent intent = new Intent(
                                this,
                                EmployerApplicationsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 4) {

                        Intent intent = new Intent(
                                this,
                                SettingsActivity.class
                        );

                        startActivity(intent);

                    } else if (which == 5) {

                        logout();
                    }
                })
                .show();
    }
    private void logout() {

        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
    protected void showSortDialog() {

    }
}