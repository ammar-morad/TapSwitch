package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.TileService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v2.5 features hub: auto-revert to a primary card, ongoing status
 * notification, launcher shortcuts, user card order, first-run explainer.
 * Every successful switch, from any path, funnels into onSwitched().
 */
public final class Features {

    private static final String PREFS = "settings";
    private static final String KEY_PRIMARY = "primary_card";
    private static final String KEY_REVERT_MIN = "revert_minutes";
    private static final String KEY_REVERT_AT = "revert_at";
    private static final String KEY_TILE_CYCLE = "tile_cycle";
    private static final String KEY_ONGOING = "ongoing_notification";
    private static final String KEY_ORDER = "card_order";
    private static final String KEY_EXPLAINER_SEEN = "explainer_seen";

    public static final int NOTIF_ONGOING = 1001;
    public static final int NOTIF_REVERT = 1002;
    public static final int NOTIF_UPDATE = 1003;
    public static final int NOTIF_AUTOMATION = 1004;

    private Features() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---- Settings values ----

    public static String primaryKey(Context c) {
        return prefs(c).getString(KEY_PRIMARY, null);
    }

    public static void setPrimaryKey(Context c, String key) {
        prefs(c).edit().putString(KEY_PRIMARY, key).apply();
    }

    public static int revertMinutes(Context c) {
        return prefs(c).getInt(KEY_REVERT_MIN, 0);
    }

    public static void setRevertMinutes(Context c, int minutes) {
        prefs(c).edit().putInt(KEY_REVERT_MIN, minutes).apply();
    }

    public static boolean tileCycle(Context c) {
        return prefs(c).getBoolean(KEY_TILE_CYCLE, true);
    }

    public static void setTileCycle(Context c, boolean value) {
        prefs(c).edit().putBoolean(KEY_TILE_CYCLE, value).apply();
    }

    public static boolean ongoingNotification(Context c) {
        return prefs(c).getBoolean(KEY_ONGOING, false);
    }

    public static void setOngoingNotification(Context c, boolean value) {
        prefs(c).edit().putBoolean(KEY_ONGOING, value).apply();
    }

    public static boolean explainerSeen(Context c) {
        return prefs(c).getBoolean(KEY_EXPLAINER_SEEN, false);
    }

    public static void setExplainerSeen(Context c) {
        prefs(c).edit().putBoolean(KEY_EXPLAINER_SEEN, true).apply();
    }

    // ---- User card order ----

    public static List<String> cardOrder(Context c) {
        String stored = prefs(c).getString(KEY_ORDER, "");
        List<String> order = new ArrayList<>();
        if (stored != null && stored.length() > 0) {
            for (String key : stored.split("\n")) {
                if (key.length() > 0) order.add(key);
            }
        }
        return order;
    }

    public static void setCardOrder(Context c, List<String> keys) {
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(key);
        }
        prefs(c).edit().putString(KEY_ORDER, sb.toString()).apply();
    }

    /** Sorts by the user's saved order; unknown cards keep discovery order after. */
    public static void applyOrder(Context c, List<PaymentServices.Entry> entries) {
        final List<String> order = cardOrder(c);
        if (order.isEmpty()) return;
        final Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < order.size(); i++) index.put(order.get(i), i);
        Collections.sort(entries, new Comparator<PaymentServices.Entry>() {
            @Override public int compare(PaymentServices.Entry a, PaymentServices.Entry b) {
                Integer ia = index.get(a.key());
                Integer ib = index.get(b.key());
                int va = ia == null ? Integer.MAX_VALUE : ia;
                int vb = ib == null ? Integer.MAX_VALUE : ib;
                return va < vb ? -1 : (va == vb ? 0 : 1);
            }
        });
    }

    // ---- Automation toggle (default OFF: any app can send the broadcast) ----

    public static boolean automationEnabled(Context c) {
        return prefs(c).getBoolean("automation_enabled", false);
    }

    public static void setAutomationEnabled(Context c, boolean value) {
        prefs(c).edit().putBoolean("automation_enabled", value).apply();
    }

    // ---- Per-card colors ----

    public static final int[] PALETTE = {
            0xFFD32F2F, 0xFFF57C00, 0xFFFBC02D, 0xFF388E3C,
            0xFF00897B, 0xFF1976D2, 0xFF7B1FA2, 0xFFC2185B};
    public static final String[] PALETTE_AR = {
            "أحمر", "برتقالي", "أصفر", "أخضر", "فيروزي", "أزرق", "بنفسجي", "وردي"};
    public static final String[] PALETTE_EN = {
            "Red", "Orange", "Yellow", "Green", "Teal", "Blue", "Purple", "Pink"};

    public static int cardColor(Context c, String key) {
        String stored = prefs(c).getString("card_colors", "");
        if (stored == null) return 0;
        for (String line : stored.split("\n")) {
            int eq = line.lastIndexOf('=');
            if (eq > 0 && line.substring(0, eq).equals(key)) {
                try { return Integer.parseInt(line.substring(eq + 1)); }
                catch (Exception ex) { return 0; }
            }
        }
        return 0;
    }

    public static void setCardColor(Context c, String key, int color) {
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        String stored = prefs(c).getString("card_colors", "");
        if (stored != null) {
            for (String line : stored.split("\n")) {
                int eq = line.lastIndexOf('=');
                if (eq > 0) {
                    try {
                        map.put(line.substring(0, eq),
                                Integer.parseInt(line.substring(eq + 1)));
                    } catch (Exception ignored) {}
                }
            }
        }
        if (color == 0) map.remove(key); else map.put(key, color);
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> e : map.entrySet()) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        prefs(c).edit().putString("card_colors", sb.toString()).apply();
    }

    // ---- Switch history (local only, latest 50) ----

    public static void logHistory(Context c, String cardName, String source) {
        String entry = System.currentTimeMillis() + "\t"
                + cardName.replace("\t", " ").replace("\n", " ")
                + "\t" + source;
        java.util.List<String> lines = historyLines(c);
        lines.add(0, entry);
        while (lines.size() > 50) lines.remove(lines.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(line);
        }
        prefs(c).edit().putString("switch_history", sb.toString()).apply();
    }

    public static java.util.List<String> historyLines(Context c) {
        java.util.List<String> lines = new ArrayList<>();
        String stored = prefs(c).getString("switch_history", "");
        if (stored != null && stored.length() > 0) {
            for (String line : stored.split("\n")) {
                if (line.length() > 0) lines.add(line);
            }
        }
        return lines;
    }

    public static void clearHistory(Context c) {
        prefs(c).edit().remove("switch_history").apply();
    }

    public static String sourceLabel(Context c, String source) {
        if ("widget".equals(source)) return Lang.t(c, "الـ Widget", "widget");
        if ("tile".equals(source)) return Lang.t(c, "مركز التحكم", "control center");
        if ("shortcut".equals(source)) return Lang.t(c, "اختصار", "shortcut");
        if ("notification".equals(source)) return Lang.t(c, "الإشعار", "notification");
        if ("auto-revert".equals(source)) return Lang.t(c, "الرجوع التلقائي", "auto-revert");
        if ("automation".equals(source)) return Lang.t(c, "الأتمتة", "automation");
        return Lang.t(c, "البرنامج", "app");
    }

    // ---- NFC-off warning (once per process/session) ----

    private static boolean nfcWarnedThisSession = false;

    public static boolean nfcOff(Context c) {
        try {
            android.nfc.NfcAdapter adapter =
                    android.nfc.NfcAdapter.getDefaultAdapter(c);
            return adapter == null || !adapter.isEnabled();
        } catch (Exception ex) {
            return false;
        }
    }

    public static void maybeWarnNfcOff(final Activity activity) {
        if (nfcWarnedThisSession || !nfcOff(activity)) return;
        nfcWarnedThisSession = true;
        new AlertDialog.Builder(activity)
                .setTitle(Lang.t(activity, "NFC مقفول", "NFC is off"))
                .setMessage(Lang.t(activity,
                        "NFC مقفول، الدفع مش هيشتغل. شغّله قبل ما تقرّب الموبايل من ماكينة الدفع.",
                        "NFC is off, payment will not work. Turn it on before tapping your phone on a payment terminal."))
                .setPositiveButton(Lang.t(activity, "إعدادات NFC", "NFC settings"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                try {
                                    activity.startActivity(new Intent(
                                            android.provider.Settings.ACTION_NFC_SETTINGS));
                                } catch (Exception ignored) {}
                            }
                        })
                .setNegativeButton(Lang.t(activity, "تمام", "OK"), null)
                .show();
    }

    // ---- Central post-switch hook ----

    public static void onSwitched(Context context, ComponentName component) {
        onSwitched(context, component, "app");
    }

    public static void onSwitched(Context context, ComponentName component,
                                  String source) {
        try {
            PaymentServices.Result result = PaymentServices.find(context);
            for (PaymentServices.Entry e : result.payment) {
                if (e.component.equals(component)) {
                    logHistory(context,
                            PaymentServices.displayName(context, e), source);
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        PaymentServices.updateWidgets(context);
        requestTileUpdate(context);
        refreshOngoingNotification(context);
        refreshShortcuts(context);
        updateAutoRevert(context, component);
    }

    public static void requestTileUpdate(Context context) {
        try {
            TileService.requestListeningState(context,
                    new ComponentName(context, TapTileService.class));
        } catch (Exception ignored) {
        }
    }

    /** Next visible card after the current default, or null if fewer than two. */
    public static PaymentServices.Entry nextCard(Context context) {
        PaymentServices.Result result = PaymentServices.find(context);
        List<PaymentServices.Entry> visible =
                PaymentServices.visiblePayment(context, result);
        if (visible.size() < 2) return null;
        int current = -1;
        for (int i = 0; i < visible.size(); i++) {
            if (visible.get(i).isDefault) { current = i; break; }
        }
        return visible.get((current + 1) % visible.size());
    }

    public static PaymentServices.Entry currentDefault(Context context) {
        PaymentServices.Result result = PaymentServices.find(context);
        for (PaymentServices.Entry e : result.payment) {
            if (e.isDefault) return e;
        }
        return null;
    }

    // ---- Auto-revert to primary ----

    private static PendingIntent revertPendingIntent(Context context) {
        Intent intent = new Intent(context, RevertReceiver.class);
        return PendingIntent.getBroadcast(context, 55, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void updateAutoRevert(Context context, ComponentName nowDefault) {
        String primary = primaryKey(context);
        int minutes = revertMinutes(context);
        if (primary == null || minutes <= 0
                || (nowDefault != null && primary.equals(nowDefault.flattenToString()))) {
            cancelAutoRevert(context);
            return;
        }
        long at = System.currentTimeMillis() + minutes * 60_000L;
        prefs(context).edit().putLong(KEY_REVERT_AT, at).apply();
        scheduleRevertAlarm(context, at);
    }

    /** Re-arm after settings change or boot, based on the current default. */
    public static void rearmAutoRevert(Context context) {
        PaymentServices.Entry current = currentDefault(context);
        long storedAt = prefs(context).getLong(KEY_REVERT_AT, 0);
        String primary = primaryKey(context);
        if (primary != null && revertMinutes(context) > 0 && current != null
                && !primary.equals(current.key()) && storedAt > System.currentTimeMillis()) {
            scheduleRevertAlarm(context, storedAt);
            return;
        }
        updateAutoRevert(context, current == null ? null : current.component);
    }

    private static void scheduleRevertAlarm(Context context, long atMillis) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis,
                        revertPendingIntent(context));
            }
        } catch (Exception ignored) {
        }
    }

    public static void cancelAutoRevert(Context context) {
        prefs(context).edit().remove(KEY_REVERT_AT).apply();
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(revertPendingIntent(context));
        } catch (Exception ignored) {
        }
    }

    // ---- Notifications ----

    public static void ensureChannels(Context context) {
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        nm.createNotificationChannel(new NotificationChannel("status",
                Lang.t(context, "الكارت الافتراضي", "Default card"),
                NotificationManager.IMPORTANCE_LOW));
        nm.createNotificationChannel(new NotificationChannel("alerts",
                Lang.t(context, "تنبيهات TapSwitch", "TapSwitch alerts"),
                NotificationManager.IMPORTANCE_DEFAULT));
    }

    public static boolean notificationsAllowed(Context context) {
        if (Build.VERSION.SDK_INT >= 33) {
            return context.checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static void refreshOngoingNotification(Context context) {
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (!ongoingNotification(context) || !notificationsAllowed(context)) {
            nm.cancel(NOTIF_ONGOING);
            return;
        }
        ensureChannels(context);
        PaymentServices.Entry current = currentDefault(context);
        String name = current == null
                ? Lang.t(context, "مفيش كارت افتراضي", "No default card")
                : PaymentServices.displayName(context, current);
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(context, 61, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent next = new Intent(context, NextCardReceiver.class);
        PendingIntent nextPi = PendingIntent.getBroadcast(context, 62, next,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = new Notification.Builder(context, "status")
                .setSmallIcon(R.drawable.ic_tile);
        if (current != null) {
            int color = cardColor(context, current.key());
            if (color != 0) builder.setColor(color);
        }
        Notification notification = builder
                .setContentTitle("TapSwitch")
                .setContentText(Lang.t(context,
                        "الافتراضي: " + name, "Default: " + name))
                .setContentIntent(openPi)
                .setOngoing(true)
                .setShowWhen(false)
                .addAction(new Notification.Action.Builder(
                        Icon.createWithResource(context, R.drawable.ic_tile),
                        Lang.t(context, "الكارت اللي بعده", "Next card"), nextPi).build())
                .build();
        try {
            nm.notify(NOTIF_ONGOING, notification);
        } catch (Exception ignored) {
        }
    }

    public static void notifyRevertFailed(Context context, String primaryName) {
        if (!notificationsAllowed(context)) return;
        ensureChannels(context);
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 63, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, "alerts")
                .setSmallIcon(R.drawable.ic_tile)
                .setContentTitle("TapSwitch")
                .setContentText(Lang.t(context,
                        "معرفتش أرجع لـ " + primaryName + " لوحدي، دوس هنا وبدّل يدوي",
                        "Could not switch back to " + primaryName + " automatically. Tap to switch manually"))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try { nm.notify(NOTIF_REVERT, notification); } catch (Exception ignored) {}
        }
    }

    // ---- Launcher shortcuts ----

    public static void refreshShortcuts(Context context) {
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            PaymentServices.Result result = PaymentServices.find(context);
            List<PaymentServices.Entry> visible =
                    PaymentServices.visiblePayment(context, result);
            List<ShortcutInfo> shortcuts = new ArrayList<>();
            int count = Math.min(visible.size(), 4);
            for (int i = 0; i < count; i++) {
                PaymentServices.Entry e = visible.get(i);
                String name = PaymentServices.displayName(context, e);
                Intent intent = new Intent(context, SwitchActivity.class);
                intent.setAction(Intent.ACTION_VIEW);
                intent.putExtra(SwitchActivity.EXTRA_PACKAGE, e.component.getPackageName());
                intent.putExtra(SwitchActivity.EXTRA_CLASS, e.component.getClassName());
                intent.putExtra(SwitchActivity.EXTRA_NAME, name);
                intent.putExtra(SwitchActivity.EXTRA_SOURCE, "shortcut");
                ShortcutInfo.Builder builder = new ShortcutInfo.Builder(
                        context, "card_" + e.key().hashCode())
                        .setShortLabel(truncate(name, 25))
                        .setLongLabel(Lang.t(context,
                                "خلي " + name + " الافتراضي",
                                "Make " + name + " the default"))
                        .setIntent(intent)
                        .setRank(i);
                Bitmap bitmap = toBitmap(e.icon);
                if (bitmap != null) {
                    builder.setIcon(Icon.createWithBitmap(bitmap));
                } else {
                    builder.setIcon(Icon.createWithResource(context, R.drawable.ic_tile));
                }
                shortcuts.add(builder.build());
            }
            sm.setDynamicShortcuts(shortcuts);
        } catch (Exception ignored) {
        }
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static Bitmap toBitmap(Drawable drawable) {
        if (drawable == null) return null;
        try {
            int size = 192;
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, size, size);
            drawable.draw(canvas);
            return bitmap;
        } catch (Exception ex) {
            return null;
        }
    }

    // ---- First-run explainer ----

    public static void showExplainer(final Activity activity) {
        String body = Lang.t(activity,
                "TapSwitch مش بديل Google Wallet.\n\n"
                + "هو مبيضيفش فيزا، ومبيخزّنش بيانات كارت، ومبيدفعش بنفسه. "
                + "الكارت بتاعك بيضاف وبيتفعّل جوه تطبيق البنك بتاعه، والدفع نفسه بيتم عن طريق تطبيق البنك.\n\n"
                + "TapSwitch دوره واحد بس: يختار أنهي تطبيق بنك هو الافتراضي للدفع بـ NFC، بدل ما تلف في إعدادات النظام كل مرة.",
                "TapSwitch is not a Google Wallet replacement.\n\n"
                + "It does not add a card, does not store card data, and does not pay by itself. "
                + "Your card is added and activated inside its own bank app, and the payment itself is made by that bank app.\n\n"
                + "TapSwitch does exactly one thing: it chooses which bank app is the NFC default, instead of you digging through system settings every time.");
        new AlertDialog.Builder(activity)
                .setTitle(Lang.t(activity, "TapSwitch بيعمل إيه؟",
                        "What does TapSwitch do?"))
                .setMessage(body)
                .setCancelable(false)
                .setPositiveButton(Lang.t(activity, "فهمت", "Got it"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                setExplainerSeen(activity);
                            }
                        })
                .show();
    }
}
