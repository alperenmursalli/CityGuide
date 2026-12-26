package com.example.cityguide.ui;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// on android 15+ the screen is drawn under the status bar and the navigation bar
// this adds the size of these bars to the padding so nothing is hidden behind them
public class InsetsHelper {

    // padding for the whole screen (all sides)
    public static void padRoot(Activity activity) {
        View root = ((ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
        pad(root, true);
    }

    // only top padding, used for the search bar on the map so the map stays full screen
    public static void padTop(View view) {
        pad(view, false);
    }

    private static void pad(View view, boolean allSides) {
        // keep the padding from the xml and add the bar sizes on top of it
        int left = view.getPaddingLeft();
        int top = view.getPaddingTop();
        int right = view.getPaddingRight();
        int bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            if (allSides) {
                v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
            } else {
                v.setPadding(left, top + bars.top, right, bottom);
            }
            return insets;
        });
    }
}
