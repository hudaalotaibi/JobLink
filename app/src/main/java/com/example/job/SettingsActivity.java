package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
public class SettingsActivity extends BaseActivity {

    private Button btnChangeEmail;
    private Button btnChangePassword;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings);

        setupToolbar(true);

        btnChangeEmail =
                findViewById(R.id.btnChangeEmail);

        btnChangePassword =
                findViewById(R.id.btnChangePassword);

        btnLogout =
                findViewById(R.id.btnLogout);

        btnChangeEmail.setOnClickListener(v -> {

            showChangeEmailDialog();

        });

        btnChangePassword.setOnClickListener(v -> {

            showChangePasswordDialog();

        });

        btnLogout.setOnClickListener(v -> {

            logout();
        });
    }

    private void logout() {

        com.google.firebase.auth.FirebaseAuth
                .getInstance()
                .signOut();

        Intent intent = new Intent(
                SettingsActivity.this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
    private void showChangePasswordDialog() {

        View view = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_change_password,
                        null
                );

        EditText etCurrentPassword =
                view.findViewById(
                        R.id.etCurrentPassword
                );

        EditText etNewPassword =
                view.findViewById(
                        R.id.etNewPassword
                );

        EditText etConfirmPassword =
                view.findViewById(
                        R.id.etConfirmPassword
                );

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Change Password")
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Change",
                                null
                        )
                        .create();

        dialog.setOnShowListener(
                dialogInterface -> {

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setOnClickListener(v -> {

                        String currentPassword =
                                etCurrentPassword
                                        .getText()
                                        .toString()
                                        .trim();

                        String newPassword =
                                etNewPassword
                                        .getText()
                                        .toString()
                                        .trim();

                        String confirmPassword =
                                etConfirmPassword
                                        .getText()
                                        .toString()
                                        .trim();

                        if (currentPassword.isEmpty()) {

                            etCurrentPassword.setError(
                                    "Enter current password"
                            );

                            return;
                        }

                        if (newPassword.isEmpty()) {

                            etNewPassword.setError(
                                    "Enter new password"
                            );

                            return;
                        }

                        if (newPassword.length() < 6) {

                            etNewPassword.setError(
                                    "Password must be at least 6 characters"
                            );

                            return;
                        }

                        if (!newPassword.equals(
                                confirmPassword)) {

                            etConfirmPassword.setError(
                                    "Passwords do not match"
                            );

                            return;
                        }

                        changePassword(
                                currentPassword,
                                newPassword,
                                dialog
                        );
                    });
                }
        );

        dialog.show();
    }
        private void changePassword(
                String currentPassword,
                String newPassword,
                AlertDialog dialog) {

            FirebaseAuth auth =
                    FirebaseAuth.getInstance();

            if (auth.getCurrentUser() == null) {

                Toast.makeText(
                        this,
                        "Please login first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String email =
                    auth.getCurrentUser()
                            .getEmail();

            if (email == null) {

                Toast.makeText(
                        this,
                        "Email not found",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setEnabled(false);

            auth.getCurrentUser()
                    .reauthenticate(
                            EmailAuthProvider.getCredential(
                                    email,
                                    currentPassword
                            )
                    )
                    .addOnSuccessListener(unused -> {

                        auth.getCurrentUser()
                                .updatePassword(
                                        newPassword
                                )
                                .addOnSuccessListener(unused2 -> {

                                    dialog.dismiss();

                                    Toast.makeText(
                                            this,
                                            "Password changed successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                })
                                .addOnFailureListener(e -> {

                                    dialog.getButton(
                                            AlertDialog.BUTTON_POSITIVE
                                    ).setEnabled(true);

                                    Toast.makeText(
                                            this,
                                            "Failed to change password: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });

                    })
                    .addOnFailureListener(e -> {

                        dialog.getButton(
                                AlertDialog.BUTTON_POSITIVE
                        ).setEnabled(true);

                        Toast.makeText(
                                this,
                                "Current password is incorrect",
                                Toast.LENGTH_SHORT
                        ).show();
                    });
        }
    private void showChangeEmailDialog() {

        View view = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_change_email,
                        null
                );

        EditText etCurrentPassword =
                view.findViewById(
                        R.id.etCurrentPassword
                );

        EditText etNewEmail =
                view.findViewById(
                        R.id.etNewEmail
                );

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Change Email")
                        .setView(view)
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .setPositiveButton(
                                "Change",
                                null
                        )
                        .create();

        dialog.setOnShowListener(
                dialogInterface -> {

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setOnClickListener(v -> {

                        String currentPassword =
                                etCurrentPassword.getText()
                                        .toString()
                                        .trim();

                        String newEmail =
                                etNewEmail.getText()
                                        .toString()
                                        .trim();

                        if (currentPassword.isEmpty()) {

                            etCurrentPassword.setError(
                                    "Enter current password"
                            );

                            return;
                        }

                        if (newEmail.isEmpty()) {

                            etNewEmail.setError(
                                    "Enter new email"
                            );

                            return;
                        }

                        if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(newEmail)
                                .matches()) {

                            etNewEmail.setError(
                                    "Enter a valid email"
                            );

                            return;
                        }

                        changeEmail(
                                currentPassword,
                                newEmail,
                                dialog
                        );
                    });
                }
        );

        dialog.show();
    }
    private void changeEmail(
            String currentPassword,
            String newEmail,
            AlertDialog dialog) {

        FirebaseAuth auth =
                FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String currentEmail =
                auth.getCurrentUser().getEmail();

        if (currentEmail == null) {

            Toast.makeText(
                    this,
                    "Current email not found",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setEnabled(false);

        auth.getCurrentUser()
                .reauthenticate(
                        EmailAuthProvider.getCredential(
                                currentEmail,
                                currentPassword
                        )
                )
                .addOnSuccessListener(unused -> {

                    auth.getCurrentUser()
                            .verifyBeforeUpdateEmail(
                                    newEmail
                            )
                            .addOnSuccessListener(unused2 -> {

                                dialog.dismiss();

                                Toast.makeText(
                                        this,
                                        "Verification email sent to "
                                                + newEmail,
                                        Toast.LENGTH_LONG
                                ).show();
                            })
                            .addOnFailureListener(e -> {

                                dialog.getButton(
                                        AlertDialog.BUTTON_POSITIVE
                                ).setEnabled(true);

                                Toast.makeText(
                                        this,
                                        "Failed to change email: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });

                })
                .addOnFailureListener(e -> {

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setEnabled(true);

                    Toast.makeText(
                            this,
                            "Current password is incorrect",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
    }
