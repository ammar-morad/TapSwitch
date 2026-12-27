package com.ammar.nfcpayswitcher;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.RemoteViews;

/** Small 1x1 widget: current default card; tap cycles to the next card. */
public class CycleWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, buildViews(context));
        }
    }

    private RemoteViews buildViews(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.widget_small);
        PaymentServices.Entry current = Features.currentDefault(context);
        if (current == null) {
            views.setTextViewText(R.id.small_name, "TapSwitch");
            views.setViewVisibility(R.id.small_icon, View.GONE);
            views.setViewVisibility(R.id.small_accent, View.GONE);
        } else {
            views.setTextViewText(R.id.small_name,
                    PaymentServices.displayName(context, current));
            Bitmap icon = toBitmap(current.icon);
            if (icon != null) {
                views.setImageViewBitmap(R.id.small_icon, icon);
                views.setViewVisibility(R.id.small_icon, View.VISIBLE);
            } else {
                views.setViewVisibility(R.id.small_icon, View.GONE);
            }
            int color = Features.cardColor(context, current.key());
            if (color != 0) {
                views.setInt(R.id.small_accent, "setBackgroundColor", color);
                views.setViewVisibility(R.id.small_accent, View.VISIBLE);
            } else {
                views.setViewVisibility(R.id.small_accent, View.GONE);
            }
        }
        Intent intent = new Intent(context, SwitchActivity.class);
        intent.putExtra(SwitchActivity.EXTRA_CYCLE, true);
        intent.putExtra(SwitchActivity.EXTRA_SOURCE, "widget");
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(context, 91, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.small_root, pending);
        return views;
    }

    private Bitmap toBitmap(Drawable drawable) {
        if (drawable == null) return null;
        try {
            int size = 120;
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, size, size);
            drawable.draw(canvas);
            return bitmap;
        } catch (Exception ex) {
            return null;
        }
    }
}
