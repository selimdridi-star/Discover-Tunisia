package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        EdgeToEdge.apply(this);

        edtEmail = findViewById(R.id.edtLoginEmail);
        edtPassword = findViewById(R.id.edtLoginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnCreateAccount = findViewById(R.id.btnOpenRegistration);

        btnLogin.setOnClickListener(v -> signIn());
        btnCreateAccount.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void signIn() {
        String email = edtEmail.getText().toString().trim();
        char[] password = edtPassword.getText().toString().toCharArray();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Enter a valid email address.");
            Arrays.fill(password, '\0');
            return;
        }
        if (password.length == 0) {
            edtPassword.setError("Enter your password.");
            Arrays.fill(password, '\0');
            return;
        }
        boolean validCredentials = LocalAccountStore.verify(this, email, password);
        Arrays.fill(password, '\0');
        if (!validCredentials) {
            Toast.makeText(this, "Email or password is incorrect.", Toast.LENGTH_LONG).show();
            return;
        }
        LocalAccountStore.setCurrentAccount(this, email);
        openApplication();
    }

    private void openApplication() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
