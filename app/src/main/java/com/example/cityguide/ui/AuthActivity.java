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

// login and register screen, the first screen of the app
public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // user did not logout last time so we go straight to the map
        User session = MockRepository.getLoggedInUser();
        if (session != null) {
            MockRepository.currentUser = session;
            startActivity(new Intent(AuthActivity.this, ExploreMapActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_auth);
        InsetsHelper.padRoot(this);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(AuthActivity.this, "please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            User found = null;
            for (User u : MockRepository.users) {
                // same username and password
                if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                    found = u;
                    break;
                }
            }

            if (found != null) {
                MockRepository.setLoggedIn(found);
                Toast.makeText(AuthActivity.this, "login success: " + username, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AuthActivity.this, ExploreMapActivity.class));
                finish();
            } else {
                Toast.makeText(AuthActivity.this, "wrong username or password", Toast.LENGTH_SHORT).show();
            }
        });

        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(AuthActivity.this, "username and password required", Toast.LENGTH_SHORT).show();
                return;
            }

            User existing = null;
            for (User u : MockRepository.users) {
                // username must not be taken
                if (u.getUsername().equalsIgnoreCase(username)) {
                    existing = u;
                    break;
                }
            }

            if (existing != null) {
                Toast.makeText(AuthActivity.this, "username already taken", Toast.LENGTH_SHORT).show();
            } else {
                // time in millis as id, then we login directly
                User newUser = new User(String.valueOf(System.currentTimeMillis()), username, username + "@example.com", password);
                MockRepository.addUser(newUser);
                MockRepository.setLoggedIn(newUser);
                Toast.makeText(AuthActivity.this, "registered: " + username, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AuthActivity.this, ExploreMapActivity.class));
                finish();
            }
        });
    }
}
