package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.SupabaseClient;

/**
 * Login screen. Signs in with email and password through Supabase Auth.
 */
public class loginPage extends AppCompatActivity {

    private EditText email;
    private EditText password;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        email = findViewById(R.id.username);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        TextView signup = findViewById(R.id.signupText);

        loginButton.setOnClickListener(v -> attemptLogin());
        signup.setOnClickListener(v -> startActivity(new Intent(this, registerPage.class)));
    }

    private void attemptLogin() {
        String emailText = email.getText().toString().trim();
        String passwordText = password.getText().toString();

        if (emailText.isEmpty() || passwordText.isEmpty()) {
            Toast.makeText(this, "Enter your email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        SupabaseClient.getInstance(this).signIn(emailText, passwordText, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                AppNavigator.goHome(loginPage.this);
            }

            @Override
            public void onError(String message) {
                loginButton.setEnabled(true);
                loginButton.setText("Login");
                Toast.makeText(loginPage.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
