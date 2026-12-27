package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Big unmistakable confirmation shown after a tile tap cycles the card:
 *  the QS panel collapses and this card names the new default. */
public class FeedbackActivity extends Activity {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_COLOR = "color";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String name = getIntent().getStringExtra(EXTRA_NAME);
        if (name == null) name = "";

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.argb(90, 6, 30, 70));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 28, 0, 0));
        int pad = Ui.dp(this, 30);
        card.setPadding(pad, Ui.dp(this, 28), pad, Ui.dp(this, 28));

        int accent = getIntent().getIntExtra(EXTRA_COLOR, 0);
        if (accent != 0) {
            View bar = new View(this);
            bar.setBackgroundColor(accent);
            card.addView(bar, new LinearLayout.LayoutParams(
                    Ui.dp(this, 72), Ui.dp(this, 7)));
        }
        TextView check = Ui.text(this, "✓", 44, true,
                accent != 0 ? accent : Ui.GREEN);
        check.setGravity(Gravity.CENTER);
        card.addView(check);

        TextView title = Ui.text(this, name, 34, true, Ui.INK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, Ui.dp(this, 6), 0, 0);
        card.addView(title);

        TextView sub = Ui.text(this, Lang.t(this,
                "بقى هو الكارت الافتراضي", "is now the default card"),
                17, false, Ui.MUTED);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, Ui.dp(this, 6), 0, 0);
        card.addView(sub);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        lp.leftMargin = lp.rightMargin = Ui.dp(this, 36);
        root.addView(card, lp);
        root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        setContentView(root);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() { if (!isFinishing()) finish(); }
        }, 1400);
    }
}
