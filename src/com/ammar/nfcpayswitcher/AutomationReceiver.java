package com.ammar.nfcpayswitcher;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;

import java.util.List;

/**
 * Automation / Tasker entry point. Send a broadcast:
 *   action  com.ammar.nfcpayswitcher.SWITCH
 *   extras  card=<display name, app label, package, or component>  OR  next=true
 * Disabled by default (Settings -> Automation) because any app can send it.
 */
public class AutomationReceiver extends BroadcastReceiver {

    public static final String ACTION_SWITCH = "com.ammar.nfcpayswitcher.SWITCH";

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (!Features.automationEnabled(context)) return;
        final PaymentServices.Entry target = resolve(context, intent);
        if (target == null) {
            notifyResult(context, Lang.t(context,
                    "الأتمتة: الكارت المطلوب مش موجود",
                    "Automation: requested card not found"));
            return;
        }
        if (target.isDefault) return;
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = Lang.directSwitch(context)
                        && PaymentServices.tryDirectSwitch(context, target.component);
                String name = PaymentServices.displayName(context, target);
                if (ok) {
                    Features.onSwitched(context, target.component, "automation");
                    notifyResult(context, Lang.t(context,
                            "بقى " + name + " هو الافتراضي",
                            name + " is now the default"));
                } else {
                    notifyResult(context, Lang.t(context,
                            "الأتمتة معرفتش تبدّل لـ " + name
                                    + " (التبديل المباشر مش متاح)",
                            "Automation could not switch to " + name
                                    + " (direct switch unavailable)"));
                }
                pending.finish();
            }
        }).start();
    }

    private PaymentServices.Entry resolve(Context context, Intent intent) {
        if (intent.getBooleanExtra("next", false)) {
            return Features.nextCard(context);
        }
        String card = intent.getStringExtra("card");
        if (card == null || card.trim().length() == 0) return null;
        String wanted = card.trim();
        PaymentServices.Result result = PaymentServices.find(context);
        List<PaymentServices.Entry> visible =
                PaymentServices.visiblePayment(context, result);
        for (PaymentServices.Entry e : visible) {
            if (wanted.equalsIgnoreCase(PaymentServices.displayName(context, e))
                    || wanted.equalsIgnoreCase(e.appLabel)
                    || wanted.equals(e.component.getPackageName())
                    || wanted.equals(e.key())) {
                return e;
            }
        }
        return null;
    }

    private void notifyResult(Context context, String text) {
        if (!Features.notificationsAllowed(context)) return;
        Features.ensureChannels(context);
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 64, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, "alerts")
                .setSmallIcon(R.drawable.ic_tile)
                .setContentTitle("TapSwitch")
                .setContentText(text)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try { nm.notify(Features.NOTIF_AUTOMATION, notification); }
            catch (Exception ignored) {}
        }
    }
}
