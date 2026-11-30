package com.example.discovertunisia;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/** Keeps page content clear of the system bars while retaining its layout padding. */
final class EdgeToEdge {

    private EdgeToEdge() { }

    static void apply(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        apply(activity, content.getChildAt(0));
    }

    static void apply(Activity activity, View content) {
        WindowCompat.enableEdgeToEdge(activity.getWindow());
        int left = content.getPaddingLeft();
        int top = content.getPaddingTop();
        int right = content.getPaddingRight();
        int bottom = content.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(left + systemBars.left, top + systemBars.top,
                    right + systemBars.right, bottom + systemBars.bottom);
            return insets;
        });
    }
}
