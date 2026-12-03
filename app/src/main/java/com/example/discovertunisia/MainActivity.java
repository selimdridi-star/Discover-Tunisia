
package com.example.discovertunisia;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(248, 242, 232));

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(20, 30, 20, 20);

        TextView title = new TextView(this);
        title.setText("Discover Tunisia 🇹🇳");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(16, 42, 67));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 12);

        mainLayout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Explore the most beautiful destinations");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 25);

        mainLayout.addView(subtitle);

        for (Destination destination : DestinationRepository.getAll()) {

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(12, 12, 12, 12);
            card.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 18);

            ImageView image = new ImageView(this);
            image.setImageResource(destination.getImageResource());
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);

            card.addView(image, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 180));

            TextView name = new TextView(this);
            name.setText(destination.getName());
            name.setTextSize(20);
            name.setTypeface(null, Typeface.BOLD);
            name.setTextColor(Color.rgb(16, 42, 67));
            name.setPadding(0, 12, 0, 5);

            card.addView(name);

            TextView details = new TextView(this);
            details.setText(destination.getGovernorate()
                    + " • " + destination.getCategory());
            details.setTextSize(15);
            details.setTextColor(Color.DKGRAY);

            card.addView(details);

            mainLayout.addView(card, cardParams);
        }

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }
}
