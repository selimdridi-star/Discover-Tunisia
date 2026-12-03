package com.example.discovertunisia;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ItineraryActivity extends AppCompatActivity {

    private LinearLayout itineraryList;
    private TextView txtEmpty;

    private final int NAVY = Color.parseColor("#102A43");
    private final int GOLD = Color.parseColor("#C99A32");
    private final int MUTED = Color.parseColor("#667085");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_itinerary);

        itineraryList = findViewById(R.id.itineraryList);
        txtEmpty = findViewById(R.id.txtItineraryEmpty);

        Button btnAdd = findViewById(R.id.btnAddDestination);
        btnAdd.setOnClickListener(view -> showDestinationPicker());

        renderItinerary();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (itineraryList != null) {
            renderItinerary();
        }
    }

    private void showDestinationPicker() {

        List<Destination> available = new ArrayList<>();
        List<String> existing = ItineraryRepository.getIds(this);

        for (Destination destination : DestinationRepository.getAll()) {
            if (!existing.contains(destination.getId())) {
                available.add(destination);
            }
        }

        if (available.isEmpty()) {
            Toast.makeText(this,
                    "All destinations are already added!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String[] names = new String[available.size()];

        for (int i = 0; i < available.size(); i++) {
            Destination destination = available.get(i);
            names[i] = destination.getName()
                    + " - " + destination.getGovernorate();
        }

        new AlertDialog.Builder(this)
                .setTitle("Choose a destination")
                .setItems(names, (dialog, which) -> {

                    String selectedId =
                            available.get(which).getId();

                    ItineraryRepository.add(this, selectedId);

                    renderItinerary();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void renderItinerary() {

        itineraryList.removeAllViews();

        List<String> places = ItineraryRepository.getIds(this);

        txtEmpty.setVisibility(
                places.isEmpty() ? View.VISIBLE : View.GONE
        );

        for (int i = 0; i < places.size(); i++) {

            String destinationId = places.get(i);

            Destination destination =
                    DestinationRepository.findById(destinationId);

            if (destination == null) {
                continue;
            }

            final String currentId = destinationId;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(20, 18, 20, 18);
            card.setBackground(createCardBackground());

            TextView number = new TextView(this);
            number.setText("STOP " + (i + 1));
            number.setTextColor(GOLD);
            number.setTextSize(12);
            number.setTypeface(null, Typeface.BOLD);

            card.addView(number);

            TextView title = new TextView(this);
            title.setText(destination.getName());
            title.setTextColor(NAVY);
            title.setTextSize(20);
            title.setTypeface(null, Typeface.BOLD);

            LinearLayout.LayoutParams titleParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            titleParams.topMargin = 6;
            card.addView(title, titleParams);

            TextView details = new TextView(this);
            details.setText(
                    destination.getGovernorate()
                            + "  •  "
                            + destination.getCategory()
            );
            details.setTextColor(MUTED);
            details.setTextSize(14);

            LinearLayout.LayoutParams detailsParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            detailsParams.topMargin = 5;
            card.addView(details, detailsParams);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            Button up = createActionButton("↑");
            Button down = createActionButton("↓");
            Button remove = createActionButton("Remove");

            addAction(actions, up);
            addAction(actions, down);
            addAction(actions, remove);

            LinearLayout.LayoutParams actionsParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            48
                    );

            actionsParams.topMargin = 14;
            card.addView(actions, actionsParams);

            up.setEnabled(i > 0);
            down.setEnabled(i < places.size() - 1);

            up.setOnClickListener(view -> {
                ItineraryRepository.moveUp(this, currentId);
                renderItinerary();
            });

            down.setOnClickListener(view -> {
                ItineraryRepository.moveDown(this, currentId);
                renderItinerary();
            });

            remove.setOnClickListener(view -> {
                ItineraryRepository.remove(this, currentId);
                renderItinerary();
            });

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.bottomMargin = 14;
            itineraryList.addView(card, cardParams);
        }
    }

    private GradientDrawable createCardBackground() {

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(22);
        background.setStroke(
                1,
                Color.parseColor("#E8EDF2")
        );

        return background;
    }

    private Button createActionButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTextColor(NAVY);

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#EDF2F7")
                )
        );

        return button;
    }

    private void addAction(LinearLayout row, Button button) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        params.setMargins(4, 0, 4, 0);
        row.addView(button, params);
    }
}
