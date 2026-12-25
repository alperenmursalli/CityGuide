package com.example.cityguide.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cityguide.R;
import com.example.cityguide.data.MockRepository;
import com.example.cityguide.model.User;

/**
 * User Authentication & Registration Screen.
 * Handles user verification and new account registration procedures.
 */
public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(AuthActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            User found = null;
            for (User u : MockRepository.users) {
                if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                    found = u;
                    break;
                }
            }

            if (found != null) {
                MockRepository.currentUser = found;
                Toast.makeText(AuthActivity.this, "Login Successful: " + username, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AuthActivity.this, ExploreMapActivity.class));
                finish();
            } else {
                Toast.makeText(AuthActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });

        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(AuthActivity.this, "Username and password required for registration", Toast.LENGTH_SHORT).show();
                return;
            }

            User existing = null;
            for (User u : MockRepository.users) {
                if (u.getUsername().equalsIgnoreCase(username)) {
                    existing = u;
                    break;
                }
            }

            if (existing != null) {
                Toast.makeText(AuthActivity.this, "This username is already taken", Toast.LENGTH_SHORT).show();
            } else {
                User newUser = new User(String.valueOf(System.currentTimeMillis()), username, username + "@example.com", password);
                MockRepository.users.add(newUser);
                MockRepository.currentUser = newUser;
                Toast.makeText(AuthActivity.this, "Registered and logged in: " + username, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AuthActivity.this, ExploreMapActivity.class));
                finish();
            }
        });
    }
}
