package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!LocalAccountStore.hasAccount(this)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        EdgeToEdge.apply(this, findViewById(R.id.main));
        TextView welcome = findViewById(R.id.txtWelcome);
        welcome.setText("Ahlan, " + LocalAccountStore.getName(this));

        Button explore = findViewById(R.id.btnExplore);
        explore.setOnClickListener(view ->
                startActivity(new Intent(this, DestinationsActivity.class)));

        Button switchAccount = findViewById(R.id.btnManageAccounts);
        switchAccount.setOnClickListener(view -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
