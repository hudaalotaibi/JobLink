package com.example.job;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
public class JobListActivity extends BaseActivity {

    private RecyclerView recyclerJobs;

    private FirebaseFirestore db;

    private List<Map<String, Object>> jobList;
    private List<Map<String, Object>> allJobs;

    private JobAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_list);

        setupToolbar(false);

        recyclerJobs = findViewById(R.id.recyclerJobs);

        recyclerJobs.setLayoutManager(
                new LinearLayoutManager(this)
        );

        jobList = new ArrayList<>();
        allJobs = new ArrayList<>();
        adapter = new JobAdapter(this, jobList);

        recyclerJobs.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

    }

    private void loadJobs() {

        db.collection("jobs")
                .whereEqualTo("status", "active")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    jobList.clear();
                    allJobs.clear();
                    for (QueryDocumentSnapshot document
                            : queryDocumentSnapshots) {

                        Map<String, Object> job =
                                new HashMap<>(document.getData());

                        job.put("jobId", document.getId());

                        jobList.add(job);
                        allJobs.add(job);

                    }

                    adapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load jobs: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
    @Override
    public void onSearchTextChanged(String text) {

        String query = text.toLowerCase().trim();

        jobList.clear();

        if (query.isEmpty()) {

            jobList.addAll(allJobs);

        } else {

            for (Map<String, Object> job : allJobs) {

                String jobTitle =
                        String.valueOf(
                                job.get("jobTitle")
                        ).toLowerCase();

                String category =
                        String.valueOf(
                                job.get("category")
                        ).toLowerCase();

                String location =
                        String.valueOf(
                                job.get("location")
                        ).toLowerCase();

                if (jobTitle.contains(query)
                        || category.contains(query)
                        || location.contains(query)) {

                    jobList.add(job);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }
    @Override
    protected void showFilterDialog() {

        View view = getLayoutInflater()
                .inflate(
                        R.layout.dialog_filter_jobs,
                        null
                );

        EditText etJobType =
                view.findViewById(R.id.etFilterJobType);

        EditText etLocation =
                view.findViewById(R.id.etFilterLocation);

        EditText etCategory =
                view.findViewById(R.id.etFilterCategory);

        EditText etMinSalary =
                view.findViewById(R.id.etFilterMinSalary);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Filter Jobs")
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setNeutralButton(
                                "Reset",
                                null
                        )
                        .setPositiveButton(
                                "Apply",
                                null
                        )
                        .create();

        dialog.setOnShowListener(
                dialogInterface -> {

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setOnClickListener(v -> {

                        String jobType =
                                etJobType.getText()
                                        .toString()
                                        .trim();

                        String location =
                                etLocation.getText()
                                        .toString()
                                        .trim();

                        String category =
                                etCategory.getText()
                                        .toString()
                                        .trim();

                        String minSalaryText =
                                etMinSalary.getText()
                                        .toString()
                                        .trim();

                        filterJobs(
                                jobType,
                                location,
                                category,
                                minSalaryText
                        );

                        dialog.dismiss();
                    });

                    dialog.getButton(
                            AlertDialog.BUTTON_NEUTRAL
                    ).setOnClickListener(v -> {

                        etJobType.setText("");
                        etLocation.setText("");
                        etCategory.setText("");
                        etMinSalary.setText("");

                        jobList.clear();
                        jobList.addAll(allJobs);

                        adapter.notifyDataSetChanged();

                        dialog.dismiss();
                    });
                }
        );

        dialog.show();
    }
    private void filterJobs(
            String jobType,
            String location,
            String category,
            String minSalaryText) {

        jobList.clear();

        double minSalary = 0;

        if (!minSalaryText.isEmpty()) {

            try {

                minSalary =
                        Double.parseDouble(
                                minSalaryText
                        );

            } catch (NumberFormatException e) {

                Toast.makeText(
                        this,
                        "Invalid salary",
                        Toast.LENGTH_SHORT
                ).show();

                jobList.addAll(allJobs);
                adapter.notifyDataSetChanged();

                return;
            }
        }

        for (Map<String, Object> job : allJobs) {

            String jobTypeValue =
                    String.valueOf(
                            job.get("jobType")
                    ).toLowerCase();

            String locationValue =
                    String.valueOf(
                            job.get("location")
                    ).toLowerCase();

            String categoryValue =
                    String.valueOf(
                            job.get("category")
                    ).toLowerCase();

            String salaryValue =
                    String.valueOf(
                            job.get("salary")
                    );

            boolean matchesJobType =
                    jobType.isEmpty()
                            || jobTypeValue.contains(
                            jobType.toLowerCase()
                    );

            boolean matchesLocation =
                    location.isEmpty()
                            || locationValue.contains(
                            location.toLowerCase()
                    );

            boolean matchesCategory =
                    category.isEmpty()
                            || categoryValue.contains(
                            category.toLowerCase()
                    );

            boolean matchesSalary = true;

            try {

                double salary =
                        Double.parseDouble(
                                salaryValue
                        );

                matchesSalary =
                        salary >= minSalary;

            } catch (NumberFormatException ignored) {
            }

            if (matchesJobType
                    && matchesLocation
                    && matchesCategory
                    && matchesSalary) {

                jobList.add(job);
            }
        }

        adapter.notifyDataSetChanged();

        if (jobList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No jobs found",
                    Toast.LENGTH_SHORT
            ).show();
        }}
        @Override
        protected void showSortDialog() {

            String[] options = {
                    "Newest",
                    "Oldest",
                    "Highest Salary",
                    "Lowest Salary"
            };

            new AlertDialog.Builder(this)
                    .setTitle("Sort Jobs")
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {

                            sortNewest();

                        } else if (which == 1) {

                            sortOldest();

                        } else if (which == 2) {

                            sortHighestSalary();

                        } else if (which == 3) {

                            sortLowestSalary();
                        }
                    })
                    .show();
        }
        private void sortNewest() {

            jobList.sort((job1, job2) -> {

                Long date1 =
                        getLongValue(job1.get("createdAt"));

                Long date2 =
                        getLongValue(job2.get("createdAt"));

                return date2.compareTo(date1);
            });

            adapter.notifyDataSetChanged();
        }
    private void sortOldest() {

        jobList.sort((job1, job2) -> {

            Long date1 =
                    getLongValue(job1.get("createdAt"));

            Long date2 =
                    getLongValue(job2.get("createdAt"));

            return date1.compareTo(date2);
        });

        adapter.notifyDataSetChanged();
    }
    private void sortHighestSalary() {

        jobList.sort((job1, job2) -> {

            double salary1 =
                    getDoubleValue(job1.get("salary"));

            double salary2 =
                    getDoubleValue(job2.get("salary"));

            return Double.compare(
                    salary2,
                    salary1
            );
        });

        adapter.notifyDataSetChanged();
    }
    private void sortLowestSalary() {

        jobList.sort((job1, job2) -> {

            double salary1 =
                    getDoubleValue(job1.get("salary"));

            double salary2 =
                    getDoubleValue(job2.get("salary"));

            return Double.compare(
                    salary1,
                    salary2
            );
        });

        adapter.notifyDataSetChanged();
    }
    private Long getLongValue(Object value) {

        if (value instanceof Number) {

            return ((Number) value).longValue();
        }

        try {

            return Long.parseLong(
                    String.valueOf(value)
            );

        } catch (Exception e) {

            return 0L;
        }
    }
    private double getDoubleValue(Object value) {

        if (value instanceof Number) {

            return ((Number) value).doubleValue();
        }

        try {

            return Double.parseDouble(
                    String.valueOf(value)
            );

        } catch (Exception e) {

            return 0;
        }
    }
    @Override
    protected void onResume() {
        super.onResume();

        loadJobs();
    }

    }
