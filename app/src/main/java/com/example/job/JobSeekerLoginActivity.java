package com.example.job;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class JobSeekerLoginActivity extends BaseActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_job_seeker_login);

        setupToolbar(true);

        auth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        TextView tvCreateAccount = findViewById(R.id.tvCreateAccount);

        btnLogin.setOnClickListener(v -> login());

        tvCreateAccount.setOnClickListener(v -> {

            Intent intent = new Intent(
                    JobSeekerLoginActivity.this,
                    JobSeekerRegisterActivity.class
            );

            startActivity(intent);
        });
    }

    private void login() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter your email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter your password");
            return;
        }

        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        Intent intent = new Intent(
                                JobSeekerLoginActivity.this,
                                JobSeekerHomeActivity.class);

                        startActivity(intent);
                        finish();
                        Toast.makeText(
                                this,
                                "Login successful",
                                Toast.LENGTH_SHORT
                        ).show();

                        // الصفحة الرئيسية للباحث عن عمل سننشئها بعد قليل
                        // Intent intent = new Intent(
                        //         JobSeekerLoginActivity.this,
                        //         JobSeekerHomeActivity.class
                        // );
                        // startActivity(intent);
                        // finish();

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";

                        Toast.makeText(
                                this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}