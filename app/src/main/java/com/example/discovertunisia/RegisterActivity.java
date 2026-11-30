package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName;
    private EditText edtEmail;
    private EditText edtPassword;
    private EditText edtConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        EdgeToEdge.apply(this);

        edtName = findViewById(R.id.edtRegisterName);
        edtEmail = findViewById(R.id.edtRegisterEmail);
        edtPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnCreateAccount.setOnClickListener(v -> createAccount());
    }

    private void createAccount() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        char[] password = edtPassword.getText().toString().toCharArray();
        char[] confirmation = edtConfirmPassword.getText().toString().toCharArray();

        if (name.isEmpty()) {
            edtName.setError("Enter your name.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Enter a valid email address.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }
        if (password.length < 8) {
            edtPassword.setError("Use at least 8 characters.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }
        if (!Arrays.equals(password, confirmation)) {
            edtConfirmPassword.setError("The passwords do not match.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }

        boolean created = LocalAccountStore.createAccount(this, name, email, password);
        Arrays.fill(password, '\0');
        Arrays.fill(confirmation, '\0');
        if (!created) {
            edtEmail.setError("An account with this email already exists.");
            return;
        }
        Toast.makeText(this, "Your account is ready. Welcome to Tunisia!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
