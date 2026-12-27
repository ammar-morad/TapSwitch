package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Design system for the redesign: deep-blue header, light sheet, green default state. */
public final class Ui {

    public static final int BLUE = Color.rgb(11, 94, 215);
    public static final int BLUE_DEEP = Color.rgb(6, 52, 130);
    public static final int BG = Color.rgb(238, 243, 249);
    public static final int INK = Color.rgb(15, 27, 45);
    public static final int MUTED = Color.rgb(91, 107, 130);
    public static final int GREEN = Color.rgb(21, 153, 71);
    public static final int GREEN_BG = Color.rgb(231, 247, 236);
    public static final int INFO_BG = Color.rgb(233, 242, 254);
    public static final int BORDER = Color.rgb(219, 228, 240);

    private Ui() {}

    public static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    public static TextView text(Activity activity, String value, int sizeSp,
                                boolean bold, int color) {
        TextView tv = new TextView(activity);
        tv.setText(value);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, sizeSp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    public static GradientDrawable rounded(Activity activity, int color, int radiusDp,
                                           int strokeColor, int strokeDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(activity, radiusDp));
        bg.setColor(color);
        if (strokeDp > 0) bg.setStroke(dp(activity, strokeDp), strokeColor);
        return bg;
    }

    /** White sheet with rounded top corners overlapping the header. */
    public static LinearLayout sheet(Activity activity, int color) {
        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        float r = dp(activity, 26);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        bg.setColor(color);
        sheet.setBackground(bg);
        int pad = dp(activity, 18);
        sheet.setPadding(pad, dp(activity, 20), pad, dp(activity, 24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = -dp(activity, 18);
        sheet.setLayoutParams(lp);
        return sheet;
    }

    public static HeaderView header(Activity activity) {
        activity.getWindow().setStatusBarColor(BLUE_DEEP);
        HeaderView header = new HeaderView(activity);
        int pad = dp(activity, 20);
        header.setPadding(pad, dp(activity, 26), pad, dp(activity, 38));
        return header;
    }

    /** Rounded square with a centered icon, used in the header and info card. */
    public static FrameLayout iconBox(Activity activity, int resId, int bgColor,
                                      int sizeDp, int iconDp, int tint) {
        FrameLayout box = new FrameLayout(activity);
        box.setBackground(rounded(activity, bgColor, 14, 0, 0));
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, sizeDp), dp(activity, sizeDp)));
        ImageView iv = new ImageView(activity);
        iv.setImageResource(resId);
        if (tint != 0) iv.setColorFilter(tint);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(activity, iconDp), dp(activity, iconDp), Gravity.CENTER);
        box.addView(iv, lp);
        return box;
    }

    /** Translucent rounded button for the header (gear / back). */
    public static TextView headerButton(Activity activity, String glyph) {
        TextView btn = text(activity, glyph, 22, false, Color.WHITE);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(rounded(activity, Color.argb(56, 255, 255, 255), 14, 0, 0));
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        return btn;
    }

    public static LinearLayout sectionHeader(Activity activity, int iconRes, String title,
                                             String subtitle, int count, String chevron) {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView iv = new ImageView(activity);
        iv.setImageResource(iconRes);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24)));
        row.addView(iv);
        TextView titleView = text(activity, title, 18, true, INK);
        titleView.setPadding(dp(activity, 10), 0, dp(activity, 10), 0);
        row.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (count >= 0) {
            TextView badge = text(activity, String.valueOf(count), 13, true, BLUE);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(rounded(activity, Color.rgb(220, 232, 250), 9, 0, 0));
            badge.setPadding(dp(activity, 10), dp(activity, 2), dp(activity, 10), dp(activity, 2));
            row.addView(badge);
        }
        if (chevron != null) {
            TextView ch = text(activity, chevron, 20, true, MUTED);
            ch.setPadding(dp(activity, 10), 0, dp(activity, 2), 0);
            row.addView(ch);
        }
        wrap.addView(row);
        if (subtitle != null) {
            TextView sub = text(activity, subtitle, 13, false, MUTED);
            sub.setPadding(dp(activity, 34), dp(activity, 2), 0, 0);
            wrap.addView(sub);
        }
        return wrap;
    }

    public static TextView pill(Activity activity, String value, int bgColor, int textColor) {
        TextView pill = text(activity, value, 13, true, textColor);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(rounded(activity, bgColor, 14, 0, 0));
        pill.setPadding(dp(activity, 12), dp(activity, 5), dp(activity, 12), dp(activity, 5));
        return pill;
    }

    /** Radio circle: green ring with a filled dot when selected, gray ring otherwise. */
    public static View radioDot(Activity activity, boolean selected) {
        View dot = new View(activity);
        int size = dp(activity, 27);
        dot.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(activity, 2), selected ? GREEN : Color.rgb(180, 192, 208));
        if (!selected) {
            dot.setBackground(ring);
            return dot;
        }
        GradientDrawable center = new GradientDrawable();
        center.setShape(GradientDrawable.OVAL);
        center.setColor(GREEN);
        LayerDrawable layer = new LayerDrawable(new android.graphics.drawable.Drawable[]{ring, center});
        int inset = dp(activity, 6);
        layer.setLayerInset(1, inset, inset, inset, inset);
        dot.setBackground(layer);
        return dot;
    }

    public static View divider(Activity activity) {
        View d = new View(activity);
        d.setBackgroundColor(BORDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1)));
        lp.setMarginStart(dp(activity, 72));
        d.setLayoutParams(lp);
        return d;
    }

    public static ImageView appIcon(Activity activity, PaymentServices.Entry e, int sizeDp) {
        ImageView iv = new ImageView(activity);
        if (e.icon != null) iv.setImageDrawable(e.icon);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, sizeDp), dp(activity, sizeDp)));
        return iv;
    }

    public static void applyDirection(Activity activity, View root) {
        root.setLayoutDirection(Lang.isArabic(activity)
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);
    }

    public static void renameDialog(final Activity activity,
                                    final PaymentServices.Entry e,
                                    final Runnable after) {
        final EditText input = new EditText(activity);
        input.setHint(Lang.t(activity, "اسم الكارت، مثال: كارت المرتب",
                "Card name, e.g. Salary card"));
        String current = PaymentServices.alias(activity, e.key());
        if (current != null) input.setText(current);
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(activity)
                .setTitle(Lang.t(activity, "تسمية ", "Rename ") + e.appLabel)
                .setView(input)
                .setPositiveButton(Lang.t(activity, "حفظ", "Save"),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                PaymentServices.setAlias(activity, e.key(),
                                        input.getText().toString());
                                PaymentServices.updateWidgets(activity);
                                Features.refreshShortcuts(activity);
                                if (after != null) after.run();
                            }
                        })
                .setNeutralButton(Lang.t(activity, "مسح الاسم", "Clear name"),
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                PaymentServices.setAlias(activity, e.key(), null);
                                PaymentServices.updateWidgets(activity);
                                Features.refreshShortcuts(activity);
                                if (after != null) after.run();
                            }
                        })
                .setNegativeButton(Lang.t(activity, "إلغاء", "Cancel"), null)
                .show();
    }
}
