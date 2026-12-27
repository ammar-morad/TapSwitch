package com.ammar.nfcpayswitcher;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

public class PayWidgetProvider extends AppWidgetProvider {

    private static final int MAX_ITEMS = 8;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            manager.updateAppWidget(id, buildViews(context));
        }
    }

    private RemoteViews buildViews(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
        views.setTextViewText(R.id.widget_title, "TapSwitch");
        views.removeAllViews(R.id.widget_items);

        PaymentServices.Result result = PaymentServices.find(context);
        List<PaymentServices.Entry> entries = PaymentServices.visiblePayment(context, result);

        if (entries.isEmpty()) {
            RemoteViews item = new RemoteViews(context.getPackageName(), R.layout.widget_item);
            item.setTextViewText(R.id.widget_item_name, Lang.t(context,
                    result.payment.isEmpty()
                            ? "مفيش خدمة دفع ظاهرة، اضغط للفتح"
                            : "كل الكروت مخفية من الإعدادات، اضغط للفتح",
                    result.payment.isEmpty()
                            ? "No payment service visible, tap to open"
                            : "All cards hidden in Settings, tap to open"));
            item.setViewVisibility(R.id.widget_item_badge, View.GONE);
            item.setViewVisibility(R.id.widget_item_icon, View.GONE);
            item.setOnClickPendingIntent(R.id.widget_item_root, mainPendingIntent(context));
            views.addView(R.id.widget_items, item);
            return views;
        }

        int count = Math.min(entries.size(), MAX_ITEMS);
        for (int i = 0; i < count; i++) {
            PaymentServices.Entry e = entries.get(i);
            String name = PaymentServices.displayName(context, e);
            RemoteViews item = new RemoteViews(context.getPackageName(), R.layout.widget_item);
            item.setTextViewText(R.id.widget_item_name, name);
            if (e.isDefault) {
                item.setInt(R.id.widget_item_root, "setBackgroundResource",
                        R.drawable.widget_item_selected_bg);
            }
            int color = Features.cardColor(context, e.key());
            if (color != 0) {
                item.setTextColor(R.id.widget_item_dot, color);
                item.setViewVisibility(R.id.widget_item_dot, View.VISIBLE);
            }
            item.setTextViewText(R.id.widget_item_badge,
                    Lang.t(context, "الافتراضي", "Default"));
            item.setViewVisibility(R.id.widget_item_badge,
                    e.isDefault ? View.VISIBLE : View.GONE);
            Bitmap icon = toBitmap(e.icon);
            if (icon != null) {
                item.setImageViewBitmap(R.id.widget_item_icon, icon);
            } else {
                item.setViewVisibility(R.id.widget_item_icon, View.GONE);
            }
            Intent intent = new Intent(context, SwitchActivity.class);
            intent.putExtra(SwitchActivity.EXTRA_PACKAGE, e.component.getPackageName());
            intent.putExtra(SwitchActivity.EXTRA_CLASS, e.component.getClassName());
            intent.putExtra(SwitchActivity.EXTRA_NAME, name);
            intent.putExtra(SwitchActivity.EXTRA_SOURCE, "widget");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pending = PendingIntent.getActivity(
                    context, e.key().hashCode(), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            item.setOnClickPendingIntent(R.id.widget_item_root, pending);
            views.addView(R.id.widget_items, item);
        }
        views.setOnClickPendingIntent(R.id.widget_root, mainPendingIntent(context));
        return views;
    }

    private PendingIntent mainPendingIntent(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, 7, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private Bitmap toBitmap(Drawable drawable) {
        if (drawable == null) return null;
        try {
            int size = 84;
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
