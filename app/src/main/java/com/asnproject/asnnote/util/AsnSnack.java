package com.asnproject.asnnote.util;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.asnproject.asnnote.R;

public final class AsnSnack {
    private static final int DURATION_MS = 4000;
    private static final int DURATION_ACTION_MS = 6000;

    private AsnSnack() {}

    public static void show(Activity a, @StringRes int message) {
        show(a, a.getString(message), null, null);
    }

    public static void show(Activity a, CharSequence message) {
        show(a, message, null, null);
    }

    public static void show(final Activity a, CharSequence message, @Nullable CharSequence action,
                            @Nullable final Runnable onAction) {
        if (a == null || a.isFinishing()) return;
        final ViewGroup content = a.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;

        final View old = content.findViewWithTag(AsnSnack.class.getName());
        if (old != null) content.removeView(old);

        Context c = a;
        Resources r = c.getResources();
        final float d = r.getDisplayMetrics().density;

        final LinearLayout bar = new LinearLayout(c);
        bar.setTag(AsnSnack.class.getName());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundResource(R.drawable.asn_snackbar_bg);
        bar.setMinimumHeight(Math.round(48 * d));
        bar.setPadding(Math.round(16 * d), Math.round(12 * d), Math.round(8 * d), Math.round(12 * d));
        bar.setClickable(true);
        bar.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

        TextView msg = new TextView(c);
        msg.setText(message);
        msg.setTextSize(14);
        msg.setIncludeFontPadding(false);
        msg.setLineSpacing(Math.round(4 * d), 1f);
        msg.setTextColor(ContextCompat.getColor(c, R.color.asn_text_primary));
        msg.setTypeface(ResourcesCompat.getFont(c, R.font.manrope_regular));
        bar.addView(msg, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Runnable[] hide = new Runnable[1];
        if (action != null && onAction != null) {
            TextView act = new TextView(c);
            act.setText(action);
            act.setTextSize(14);
            act.setIncludeFontPadding(false);
            act.setGravity(Gravity.CENTER);
            act.setMinHeight(Math.round(48 * d));
            act.setPadding(Math.round(12 * d), 0, Math.round(12 * d), 0);
            act.setTextColor(ContextCompat.getColor(c, R.color.asn_link));
            act.setTypeface(ResourcesCompat.getFont(c, R.font.manrope_semibold));
            act.setStateListAnimator(AnimatorInflater.loadStateListAnimator(c, R.animator.asn_press_scale));
            act.setClickable(true);
            act.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (hide[0] != null) bar.removeCallbacks(hide[0]);
                    dismiss(content, bar);
                    onAction.run();
                }
            });
            bar.addView(act, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        int m = Math.round(16 * d);
        lp.setMargins(m, 0, m, m + bottomInset(a, content));
        content.addView(bar, lp);

        bar.setAlpha(0f);
        bar.setTranslationY(16 * d);
        bar.animate().alpha(1f).translationY(0f).setDuration(250)
                .setInterpolator(AnimationUtils.loadInterpolator(c, R.interpolator.asn_ease_decelerate)).start();

        hide[0] = new Runnable() {
            @Override public void run() { dismiss(content, bar); }
        };
        bar.postDelayed(hide[0], action != null ? DURATION_ACTION_MS : DURATION_MS);
    }

    private static void dismiss(final ViewGroup content, final View bar) {
        if (bar.getParent() == null) return;
        bar.animate().cancel();
        bar.animate().alpha(0f).setDuration(150).setListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                content.removeView(bar);
            }
        }).start();
    }

    private static int bottomInset(Activity a, ViewGroup content) {
        WindowInsets wi = content.getRootWindowInsets();
        if (wi == null) return 0;
        int bars = Build.VERSION.SDK_INT >= 30
                ? wi.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).bottom
                : wi.getSystemWindowInsetBottom();
        int[] loc = new int[2];
        content.getLocationInWindow(loc);
        int decorH = a.getWindow().getDecorView().getHeight();
        int below = Math.max(0, decorH - (loc[1] + content.getHeight()));
        return Math.max(0, bars - below);
    }
}
