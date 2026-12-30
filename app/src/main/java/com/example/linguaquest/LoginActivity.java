package com.example.linguaquest;

import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.common.SignInButton;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Start Animated Gradient Background
        LinearLayout rootLayout = findViewById(R.id.loginRootLayout);
        if (rootLayout.getBackground() instanceof AnimationDrawable) {
            AnimationDrawable animDrawable = (AnimationDrawable) rootLayout.getBackground();
            animDrawable.setEnterFadeDuration(1500);
            animDrawable.setExitFadeDuration(1500);
            animDrawable.start();
        }

        // 2. Smooth Slide-Up & Fade-In Animation for Logo & Card
        ImageView ivLogo = findViewById(R.id.ivLoginLogo);
        LinearLayout loginCard = findViewById(R.id.loginCard);

        ivLogo.setAlpha(0f);
        ivLogo.animate().alpha(1f).setDuration(800).start();

        loginCard.setAlpha(0f);
        loginCard.setTranslationY(80f);
        loginCard.animate().alpha(1f).translationY(0f).setDuration(700).start();

        // 3. Initialize Views & Database
        dbHelper = new DatabaseHelper(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        SignInButton btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);

        // 4. Dynamic Login / Auto-Register Listener
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "Please enter your email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.loginOrRegisterUser(email, pass)) {
                Toast.makeText(this, "Welcome, " + email, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, QuizActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Incorrect password for this email!", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Forgot Password Listener
        tvForgotPassword.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Enter your email first to reset password", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.resetPassword(email, "123456")) {
                Toast.makeText(this, "Password reset to 123456!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Email not registered yet", Toast.LENGTH_SHORT).show();
            }
        });

        // 6. Quick Google Sign-In Listener
        btnGoogleSignIn.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String name = TextUtils.isEmpty(email) ? "Google Learner" : email;
            Toast.makeText(this, "Signed in as " + name, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });
    }
}
