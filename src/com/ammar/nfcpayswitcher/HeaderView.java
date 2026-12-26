package com.ammar.nfcpayswitcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;

/** Deep-blue header with soft wave shapes, matching the redesign reference. */
public class HeaderView extends LinearLayout {

    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HeaderView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(6, 52, 130), Color.rgb(11, 94, 215), Color.rgb(18, 128, 232)});
        setBackground(bg);
        wavePaint.setColor(Color.argb(70, 90, 170, 255));
        wavePaint.setStyle(Paint.Style.FILL);
        wavePaint2.setColor(Color.argb(45, 160, 210, 255));
        wavePaint2.setStyle(Paint.Style.FILL);
        setWillNotDraw(false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        Path p = new Path();
        p.moveTo(w * 0.35f, h);
        p.cubicTo(w * 0.55f, h * 0.55f, w * 0.75f, h * 1.05f, w, h * 0.45f);
        p.lineTo(w, h);
        p.close();
        canvas.drawPath(p, wavePaint);
        Path p2 = new Path();
        p2.moveTo(w * 0.55f, h);
        p2.cubicTo(w * 0.72f, h * 0.62f, w * 0.88f, h * 1.0f, w, h * 0.68f);
        p2.lineTo(w, h);
        p2.close();
        canvas.drawPath(p2, wavePaint2);
    }
}
