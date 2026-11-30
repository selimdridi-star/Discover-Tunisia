package com.example.discovertunisia;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DestinationDetailsActivity extends AppCompatActivity {
    private Destination destination;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destination_details);
        EdgeToEdge.apply(this);

        String id = getIntent().getStringExtra("destination_id");
        destination = DestinationRepository.findById(id);
        if (destination == null) {
            Toast.makeText(this, "Destination not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView name = findViewById(R.id.txtDestinationName);
        TextView location = findViewById(R.id.txtDestinationLocation);
        TextView category = findViewById(R.id.txtDestinationCategory);
        TextView description = findViewById(R.id.txtDestinationDescription);
        ImageView image = findViewById(R.id.imgDestination);
        name.setText(destination.getName());
        location.setText(destination.getGovernorate() + ", Tunisia");
        category.setText(destination.getCategory());
        description.setText(destination.getDescription());
        if (destination.getImageResource() == 0) image.setVisibility(View.GONE);
        else image.setImageResource(destination.getImageResource());

        Button map = findViewById(R.id.btnOpenMap);
        map.setOnClickListener(view -> openLink(Uri.parse("geo:" + destination.getLatitude() + ","
                + destination.getLongitude() + "?q=" + destination.getLatitude() + ","
                + destination.getLongitude() + "(" + Uri.encode(destination.getName()) + ")")));
        Button source = findViewById(R.id.btnOpenSource);
        source.setOnClickListener(view -> openLink(Uri.parse(destination.getSourceUrl())));
    }

    private void openLink(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (intent.resolveActivity(getPackageManager()) != null) startActivity(intent);
        else Toast.makeText(this, "No app is available to open this link.", Toast.LENGTH_SHORT).show();
    }
}