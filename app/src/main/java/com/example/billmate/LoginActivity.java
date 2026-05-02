package com.example.billmate;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginBtn;
    private TextView signupLink;
    private ImageView logo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginBtn = findViewById(R.id.login_btn);
        signupLink = findViewById(R.id.signup_link);
        logo = findViewById(R.id.app_logo);

        // Interactive Logo Animation (Floating & Pulsing)
        if (logo != null) {
            ObjectAnimator pulseX = ObjectAnimator.ofFloat(logo, "scaleX", 1.0f, 1.1f, 1.0f);
            ObjectAnimator pulseY = ObjectAnimator.ofFloat(logo, "scaleY", 1.0f, 1.1f, 1.0f);
            ObjectAnimator floatY = ObjectAnimator.ofFloat(logo, "translationY", 0f, -20f, 0f);

            pulseX.setDuration(3000);
            pulseX.setRepeatCount(ObjectAnimator.INFINITE);

            pulseY.setDuration(3000);
            pulseY.setRepeatCount(ObjectAnimator.INFINITE);

            floatY.setDuration(4000);
            floatY.setRepeatCount(ObjectAnimator.INFINITE);

            pulseX.start();
            pulseY.start();
            floatY.start();
        }

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailInput.getText().toString();
                String pass = passwordInput.getText().toString();

                if (email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please enter all details", Toast.LENGTH_SHORT).show();
                } else {
                    // Save to prefs for profile
                    android.content.SharedPreferences prefs = getSharedPreferences("BillMatePrefs", MODE_PRIVATE);
                    prefs.edit().putString("user_email", email).apply();

                    // Simple login logic
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        signupLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
    }
}



