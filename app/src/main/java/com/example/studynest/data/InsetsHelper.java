package com.example.studynest.data;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Android 15+ draws apps edge-to-edge. This keeps every screen's content
 * below the action bar and above the navigation bar / keyboard.
 */
public final class InsetsHelper {

    private InsetsHelper() { }

    public static void padForSystemBars(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        View root = content.getChildAt(0);
        final int left = root.getPaddingLeft();
        final int top = root.getPaddingTop();
        final int right = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();
        // [0] = extra top space needed under the action bar, [1..3] = left/right/bottom insets
        final int[] extra = new int[4];

        Runnable apply = () -> root.setPadding(left + extra[1], top + extra[0],
                right + extra[2], bottom + extra[3]);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            extra[1] = bars.left;
            extra[2] = bars.right;
            extra[3] = Math.max(bars.bottom, ime.bottom);
            apply.run();
            return insets;
        });

        // Measure where the action bar really ends and push the content below it.
        View actionBar = activity.getWindow().getDecorView()
                .findViewById(androidx.appcompat.R.id.action_bar_container);
        if (actionBar != null) {
            root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                if (actionBar.getVisibility() != View.VISIBLE) return;
                int[] barPos = new int[2];
                int[] rootPos = new int[2];
                actionBar.getLocationInWindow(barPos);
                root.getLocationInWindow(rootPos);
                int overlap = Math.max(0, barPos[1] + actionBar.getHeight() - rootPos[1]);
                if (overlap != extra[0]) {
                    extra[0] = overlap;
                    apply.run();
                }
            });
        }
    }

    /** For a screen without an action bar: also pad the header for the status bar. */
    public static void padForSystemBars(Activity activity, View header, int headerBaseTopPadding) {
        padForSystemBars(activity);
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), headerBaseTopPadding + bars.top,
                    v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }
}
