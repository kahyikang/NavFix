package my.edu.utar.navfix.member4.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.TextView;

import my.edu.utar.navfix.member4.AppSettings;

public final class UiHelpers {
    private UiHelpers() {
    }

    public static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static GradientDrawable background(int color, int radiusDp, Context context) {
        GradientDrawable result = new GradientDrawable();
        result.setColor(color);
        result.setCornerRadius(dp(context, radiusDp));
        return result;
    }

    public static TextView text(Context context, String content, int sizeSp, boolean bold, int color) {
        TextView view = new TextView(context);
        view.setText(content);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }
        return view;
    }

    public static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 15), dp(context, 13), dp(context, 15), dp(context, 13));
        GradientDrawable bg = background(Color.WHITE, 12, context);
        bg.setStroke(dp(context, 1), Color.rgb(217, 226, 239));
        card.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(context, 10);
        card.setLayoutParams(params);
        return card;
    }

    // Translate the four backend statuses into consistent NavFix UI colours.
    public static int statusBackground(String status) {
        if (AppSettings.RESOLVED.equals(status)) {
            return Color.rgb(220, 247, 228);
        }
        if (AppSettings.PENDING.equals(status)) {
            return Color.rgb(255, 236, 199);
        }
        if (AppSettings.IN_PROGRESS.equals(status)) {
            return Color.rgb(221, 238, 255);
        }
        return Color.rgb(240, 234, 255);
    }

    public static int statusForeground(String status) {
        if (AppSettings.RESOLVED.equals(status)) {
            return Color.rgb(17, 109, 66);
        }
        if (AppSettings.PENDING.equals(status)) {
            return Color.rgb(138, 83, 16);
        }
        if (AppSettings.IN_PROGRESS.equals(status)) {
            return Color.rgb(20, 78, 147);
        }
        return Color.rgb(93, 64, 151);
    }

    public static TextView statusBadge(Context context, String status) {
        TextView badge = text(context, status, 13, true, statusForeground(status));
        badge.setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5));
        badge.setBackground(background(statusBackground(status), 8, context));
        return badge;
    }
}
