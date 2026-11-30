package com.example.discover_tunisia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
public class DestinationsActivity extends AppCompatActivity{
    private final List<Button> destinationButtons = new ArrayList<>();
    private List<Destination> destinations;
    private EditText edtSearch;
    private Spinner spGovernorate;
    private Spinner spCategory;
    private TextView txtNoResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destinations);
        EdgeToEdge.apply(this);

        edtSearch = findViewById(R.id.edtSearch);
        spGovernorate = findViewById(R.id.spGovernorate);
        spCategory = findViewById(R.id.spCategory);
        txtNoResults = findViewById(R.id.txtNoResults);
        LinearLayout list = findViewById(R.id.destinationList);
        destinations = DestinationRepository.getAll();

        for (Destination destination : destinations) {
            Button button = new Button(this);
            button.setText(destination.getName() + "  ·  " + destination.getGovernorate()
                    + "\n" + destination.getCategory());
            button.setAllCaps(false);
            button.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
            button.setTextColor(getColor(R.color.navy));
            button.setBackgroundResource(R.drawable.card_background);
            button.setPadding(20, 8, 20, 8);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 68);
            params.topMargin = 10;
            list.addView(button, params);
            button.setOnClickListener(view -> openDestination(destination));
            destinationButtons.add(button);
        }

        setSpinnerAdapter(spGovernorate, getGovernorates(), "All Governorates");
        setSpinnerAdapter(spCategory, getCategories(), "All Categories");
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
        String search = edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        String governorate = spGovernorate.getSelectedItem().toString();
        String category = spCategory.getSelectedItem().toString();
        int visibleCount = 0;
        for (int i = 0; i < destinations.size(); i++) {
            Destination destination = destinations.get(i);
            String text = (destination.getName() + " " + destination.getGovernorate() + " "
                    + destination.getCategory() + " " + destination.getDescription()).toLowerCase(Locale.ROOT);
            boolean visible = text.contains(search)
                    && ("All Governorates".equals(governorate) || destination.getGovernorate().equals(governorate))
                    && ("All Categories".equals(category) || destination.getCategory().equals(category));
            destinationButtons.get(i).setVisibility(visible ? View.VISIBLE : View.GONE);
            if (visible) visibleCount++;
        }
        txtNoResults.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
    }

    private void openDestination(Destination destination) {
        Intent intent = new Intent(this, DestinationDetailsActivity.class);
        intent.putExtra("destination_id", destination.getId());
        startActivity(intent);
    }


}
