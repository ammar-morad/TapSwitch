package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Update check against GitHub releases. This is the app's only internet use:
 * one GET to the GitHub API, at most once a day on open (plus manual checks),
 * sending nothing about the user or the phone beyond a plain User-Agent.
 */
public final class Updates {

    private static final String PREFS = "settings";
    private static final String KEY_ENABLED = "update_notifications";
    private static final String KEY_LAST_CHECK = "update_last_check";
    private static final String KEY_LAST_NOTIFIED = "update_last_notified";
    private static final String KEY_LATEST = "update_latest_known";
    private static final String KEY_LATEST_URL = "update_latest_url";
    private static final String API_URL =
            "https://api.github.com/repos/ammar-morad/TapSwitch/releases/latest";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private Updates() {}

    public static boolean enabled(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context c, boolean value) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, value).apply();
    }

    public static String currentVersion(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception ex) {
            return "0";
        }
    }

    /** Latest version seen by any successful check, or null if never checked.
     *  Lets the home screen show current/latest without touching the network. */
    public static String latestKnown(Context c) {
        String tag = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LATEST, null);
        return tag == null ? null : stripV(tag);
    }

    public static boolean updateAvailable(Context c) {
        String latest = latestKnown(c);
        return latest != null
                && compareVersions(latest, currentVersion(c)) > 0;
    }

    /** Automatic check on app open: at most once per 24h, silent on failure. */
    public static void maybeCheck(Activity activity) {
        if (!enabled(activity)) return;
        long last = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_CHECK, 0);
        if (System.currentTimeMillis() - last < DAY_MS) return;
        check(activity, false);
    }

    public static void check(Activity activity, boolean manual) {
        check(activity, manual, null);
    }

    public static void check(final Activity activity, final boolean manual,
                             final Runnable after) {
        new Thread(new Runnable() {
            @Override public void run() {
                String[] release = fetchLatest();
                final SharedPreferences prefs = activity.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);
                if (release != null) {
                    prefs.edit().putLong(KEY_LAST_CHECK,
                            System.currentTimeMillis())
                            .putString(KEY_LATEST, release[0])
                            .putString(KEY_LATEST_URL, release[1])
                            .apply();
                }
                final String tag = release == null ? null : release[0];
                final String url = release == null ? null : release[1];
                final boolean newer = tag != null
                        && compareVersions(stripV(tag), currentVersion(activity)) > 0;
                activity.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (release == null) {
                            if (manual) {
                                Toast.makeText(activity, Lang.t(activity,
                                        "معرفتش أتحقق من التحديثات، شوف النت",
                                        "Could not check for updates, check your connection"),
                                        Toast.LENGTH_LONG).show();
                            }
                            if (after != null) after.run();
                            return;
                        }
                        if (!newer) {
                            if (manual) {
                                Toast.makeText(activity, Lang.t(activity,
                                        "انت على أحدث نسخة (" + currentVersion(activity) + ")",
                                        "You are on the latest version (" + currentVersion(activity) + ")"),
                                        Toast.LENGTH_LONG).show();
                            }
                            if (after != null) after.run();
                            return;
                        }
                        String lastNotified = prefs.getString(KEY_LAST_NOTIFIED, "");
                        boolean alreadyNotified = tag.equals(lastNotified);
                        if (enabled(activity) && !alreadyNotified) {
                            notifyUpdate(activity, tag, url);
                            prefs.edit().putString(KEY_LAST_NOTIFIED, tag).apply();
                        }
                        if (manual || !alreadyNotified) {
                            showUpdateDialog(activity, tag, url);
                        }
                        if (after != null) after.run();
                    }
                });
            }
        }).start();
    }

    private static String stripV(String tag) {
        return tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
    }

    static int compareVersions(String a, String b) {
        String[] pa = a.split("[^0-9]+");
        String[] pb = b.split("[^0-9]+");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int va = i < pa.length && pa[i].length() > 0 ? parseInt(pa[i]) : 0;
            int vb = i < pb.length && pb[i].length() > 0 ? parseInt(pb[i]) : 0;
            if (va != vb) return va < vb ? -1 : 1;
        }
        return 0;
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception ex) { return 0; }
    }

    /** Returns {tag_name, html_url} or null on any failure. */
    private static String[] fetchLatest() {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(API_URL).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "TapSwitch");
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            if (conn.getResponseCode() != 200) return null;
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            String json = sb.toString();
            String tag = extract(json, "tag_name");
            String url = extract(json, "html_url");
            if (tag == null) return null;
            if (url == null) url = "https://github.com/ammar-morad/TapSwitch/releases";
            return new String[]{tag, url};
        } catch (Exception ex) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String extract(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static void notifyUpdate(Context context, String tag, String url) {
        if (!Features.notificationsAllowed(context)) return;
        Features.ensureChannels(context);
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        PendingIntent pi = PendingIntent.getActivity(context, 64, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, "alerts")
                .setSmallIcon(R.drawable.ic_tile)
                .setContentTitle(Lang.t(context,
                        "في نسخة جديدة من TapSwitch",
                        "A new TapSwitch version is available"))
                .setContentText(Lang.t(context,
                        "النسخة " + tag + " نزلت، دوس للتنزيل",
                        "Version " + tag + " is out, tap to download"))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try { nm.notify(Features.NOTIF_UPDATE, notification); }
            catch (Exception ignored) {}
        }
    }

    private static void showUpdateDialog(final Activity activity,
                                         String tag, final String url) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        new AlertDialog.Builder(activity)
                .setTitle(Lang.t(activity, "في تحديث جديد", "Update available"))
                .setMessage(Lang.t(activity,
                        "النسخة " + tag + " من TapSwitch نزلت على GitHub. تنزّلها؟",
                        "TapSwitch " + tag + " is out on GitHub. Download it?"))
                .setPositiveButton(Lang.t(activity, "تنزيل", "Download"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                try {
                                    activity.startActivity(new Intent(
                                            Intent.ACTION_VIEW, Uri.parse(url)));
                                } catch (Exception ignored) {
                                }
                            }
                        })
                .setNegativeButton(Lang.t(activity, "بعدين", "Later"), null)
                .show();
    }
}
