package com.example.teste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private static final String VALID_LOGIN = "Adm";
    private static final String VALID_PASSWORD = "Adm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText usernameEditText = findViewById(R.id.edit_username);
        TextInputEditText passwordEditText = findViewById(R.id.edit_password);
        Button loginButton = findViewById(R.id.button_login);

        loginButton.setOnClickListener(view -> {
            String username = usernameEditText.getText() != null
                    ? usernameEditText.getText().toString().trim()
                    : "";
            String password = passwordEditText.getText() != null
                    ? passwordEditText.getText().toString().trim()
                    : "";

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.login_error_empty, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!VALID_LOGIN.equals(username) || !VALID_PASSWORD.equals(password)) {
                Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, TableControlActivity.class));
        });
    }
}