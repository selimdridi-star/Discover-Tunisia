package com.example.discover_tunisia;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;

public class DestinationsActivity extends AppCompatActivity {
    private final List<View> destinationCards = new ArrayList<>();
    private List<Destination> destinations;
    private EditText edtSearch;
    private Spinner spGovernorate;
    private Spinner spCategory;
    private TextView txtNoResults;
    private TextView txtDestinationCount;
    private LinearLayout destinationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_destinations);

        edtSearch = findViewById(R.id.edtSearch);
        spGovernorate = findViewById(R.id.spGovernorate);
        spCategory = findViewById(R.id.spCategory);
        txtNoResults = findViewById(R.id.txtNoResults);
        txtDestinationCount = findViewById(R.id.txtDestinationCount);
        destinationList = findViewById(R.id.destinationList);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());

        View root = findViewById(R.id.destinationsRoot);
        int initialLeft = root.getPaddingLeft();
        int initialTop = root.getPaddingTop();
        int initialRight = root.getPaddingRight();
        int initialBottom = root.getPaddingBottom();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars());
            view.setPadding(initialLeft + bars.left, initialTop + bars.top,
                    initialRight + bars.right, initialBottom + bars.bottom);
            return insets;
        });

        destinations = DestinationRepository.getAll();

        for (Destination destination : destinations) {
            View card = createDestinationCard(destination);
            destinationList.addView(card);
            destinationCards.add(card);
        }

        setSpinnerAdapter(spGovernorate, getGovernorates(), getString(R.string.all_governorates));
        setSpinnerAdapter(spCategory, getCategories(), getString(R.string.all_categories));
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDestinations();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterDestinations();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
        spGovernorate.setOnItemSelectedListener(listener);
        spCategory.setOnItemSelectedListener(listener);
    }

    private void setSpinnerAdapter(Spinner spinner, List<String> values, String allLabel) {
        values.add(0, allLabel);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private List<String> getGovernorates() {
        List<String> values = new ArrayList<>();
        for (Destination destination : destinations) {
            if (!values.contains(destination.getGovernorate())) values.add(destination.getGovernorate());
        }
        return values;
    }

    private List<String> getCategories() {
        List<String> values = new ArrayList<>();
        for (Destination destination : destinations) {
            if (!values.contains(destination.getCategory())) values.add(destination.getCategory());
        }
        return values;
    }

    private void filterDestinations() {
        if (spGovernorate.getSelectedItem() == null || spCategory.getSelectedItem() == null) return;
        String search = normalize(edtSearch.getText().toString());
        String governorate = spGovernorate.getSelectedItem().toString();
        String category = spCategory.getSelectedItem().toString();
        int visibleCount = 0;
        for (int i = 0; i < destinations.size(); i++) {
            Destination destination = destinations.get(i);
            String text = normalize(destination.getName() + " " + destination.getGovernorate() + " "
                    + destination.getCategory() + " " + destination.getDescription());
            boolean visible = text.contains(search)
                    && (getString(R.string.all_governorates).equals(governorate)
                    || normalize(destination.getGovernorate()).equals(normalize(governorate)))
                    && (getString(R.string.all_categories).equals(category)
                    || normalize(destination.getCategory()).equals(normalize(category)));
            destinationCards.get(i).setVisibility(visible ? View.VISIBLE : View.GONE);
            if (visible) visibleCount++;
        }
        txtDestinationCount.setText(getString(R.string.destination_count, visibleCount));
        txtNoResults.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
    }

    private View createDestinationCard(Destination destination) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(14);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(18));
        card.setCardElevation(dp(2));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(0xFFE9E2D7);
        card.setCardBackgroundColor(0xFFFFFFFF);
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(getString(R.string.destination_card_description,
                destination.getName(), destination.getGovernorate()));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(14), dp(12));
        card.addView(row);

        ImageView image = new ImageView(this);
        image.setImageResource(destination.getImageResource() == 0
                ? R.drawable.destination_placeholder : destination.getImageResource());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(destination.getName());
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(96), dp(96));
        imageParams.setMarginEnd(dp(14));
        row.addView(image, imageParams);

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(textColumn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView category = new TextView(this);
        category.setText(destination.getCategory());
        category.setTextColor(0xFF147D78);
        category.setTextSize(11);
        category.setTypeface(null, Typeface.BOLD);
        category.setBackgroundResource(R.drawable.category_pill);
        category.setPadding(dp(9), dp(4), dp(9), dp(4));
        textColumn.addView(category);

        TextView name = new TextView(this);
        name.setText(destination.getName());
        name.setTextColor(getColor(R.color.navy));
        name.setTextSize(17);
        name.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameParams.topMargin = dp(7);
        textColumn.addView(name, nameParams);

        TextView governorate = new TextView(this);
        governorate.setText(destination.getGovernorate());
        governorate.setTextColor(getColor(R.color.ink_muted));
        governorate.setTextSize(13);
        LinearLayout.LayoutParams governorateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        governorateParams.topMargin = dp(2);
        textColumn.addView(governorate, governorateParams);

        TextView description = new TextView(this);
        description.setText(destination.getDescription());
        description.setTextColor(getColor(R.color.ink_muted));
        description.setTextSize(12);
        description.setMaxLines(2);
        description.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(6);
        textColumn.addView(description, descriptionParams);

        card.setOnClickListener(view -> openDestination(destination));
        return card;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private void openDestination(Destination destination) {
        Intent intent = new Intent(this, DestinationDetailsActivity.class);
        intent.putExtra(DestinationDetailsActivity.EXTRA_DESTINATION_ID, destination.getId());
        startActivity(intent);
    }


}
