package com.example.cc;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.SupabaseClient;

/**
 * Sign up screen. Creates a Supabase account as a buyer or a farmer.
 */
public class registerPage extends AppCompatActivity {

    private EditText name;
    private EditText email;
    private EditText password;
    private RadioGroup role;
    private Button registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_page);

        name = findViewById(R.id.registerName);
        email = findViewById(R.id.registerEmail);
        password = findViewById(R.id.registerPassword);
        role = findViewById(R.id.registerRole);
        registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.loginLink).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String nameText = name.getText().toString().trim();
        String emailText = email.getText().toString().trim();
        String passwordText = password.getText().toString();
        String roleText = role.getCheckedRadioButtonId() == R.id.roleFarmer ? "FARMER" : "BUYER";

        if (nameText.isEmpty()) {
            name.setError("Enter your name");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
            email.setError("Enter a valid email");
            return;
        }
        if (passwordText.length() < 6) {
            password.setError("Use at least 6 characters");
            return;
        }

        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");

        SupabaseClient client = SupabaseClient.getInstance(this);
        client.signUp(emailText, passwordText, nameText, roleText, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                if (client.getSession().isLoggedIn()) {
                    AppNavigator.goHome(registerPage.this);
                } else {
                    Toast.makeText(registerPage.this,
                            "Account created. Check your email to confirm it, then log in.",
                            Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onError(String message) {
                registerButton.setEnabled(true);
                registerButton.setText("Create account");
                Toast.makeText(registerPage.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
