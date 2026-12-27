package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.drawable.Drawable;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.CardEmulation;
import android.nfc.cardemulation.HostApduService;
import android.nfc.cardemulation.OffHostApduService;
import android.provider.Settings;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Discovers NFC card-emulation services registered by other apps and asks
 * Android (through its own confirmation dialog) to make one of them the
 * default payment service. This app never touches card data, bank apps,
 * or the payment transaction itself.
 */
public final class PaymentServices {

    public static final int REQUEST_CHANGE_DEFAULT = 42;
    private static final String PREFS = "aliases";

    private PaymentServices() {}

    public static final class Entry {
        public ComponentName component;
        public String appLabel;
        public String serviceLabel;
        public Drawable icon;
        public boolean enabled;
        public boolean isDefault;
        public Set<String> categories = new LinkedHashSet<>();

        public boolean isPayment() {
            return categories.contains(CardEmulation.CATEGORY_PAYMENT);
        }

        public String key() {
            return component.flattenToString();
        }
    }

    public static final class Result {
        public final List<Entry> payment = new ArrayList<>();
        public final List<Entry> other = new ArrayList<>();
    }

    public static Result find(Context context) {
        Result result = new Result();
        Map<String, Entry> byKey = new LinkedHashMap<>();
        collect(context, HostApduService.SERVICE_INTERFACE,
                HostApduService.SERVICE_META_DATA, byKey);
        collect(context, OffHostApduService.SERVICE_INTERFACE,
                OffHostApduService.SERVICE_META_DATA, byKey);

        CardEmulation cardEmulation = cardEmulation(context);
        for (Entry e : byKey.values()) {
            if (cardEmulation != null) {
                try {
                    e.isDefault = cardEmulation.isDefaultServiceForCategory(
                            e.component, CardEmulation.CATEGORY_PAYMENT);
                } catch (Exception ignored) {
                    e.isDefault = false;
                }
            }
            if (e.isPayment()) {
                result.payment.add(e);
            } else {
                result.other.add(e);
            }
        }
        Comparator<Entry> order = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.isDefault != b.isDefault) return a.isDefault ? -1 : 1;
                if (a.enabled != b.enabled) return a.enabled ? -1 : 1;
                return displayName(context, a).compareToIgnoreCase(displayName(context, b));
            }
        };
        Collections.sort(result.payment, order);
        Collections.sort(result.other, order);
        return result;
    }

    private static void collect(Context context, String action, String metaName,
                                Map<String, Entry> byKey) {
        PackageManager pm = context.getPackageManager();
        Intent intent = new Intent(action);
        List<ResolveInfo> infos;
        try {
            infos = pm.queryIntentServices(intent,
                    PackageManager.GET_META_DATA | PackageManager.MATCH_ALL);
        } catch (Exception ex) {
            return;
        }
        if (infos == null) return;
        for (ResolveInfo info : infos) {
            ServiceInfo si = info.serviceInfo;
            if (si == null || si.packageName == null || si.name == null) continue;
            if (si.packageName.equals(context.getPackageName())) continue;
            ComponentName component = new ComponentName(si.packageName, si.name);
            String key = component.flattenToString();
            if (byKey.containsKey(key)) continue;

            Entry e = new Entry();
            e.component = component;
            e.enabled = si.enabled;
            CharSequence appLabel = si.applicationInfo != null
                    ? si.applicationInfo.loadLabel(pm) : si.packageName;
            e.appLabel = appLabel != null ? appLabel.toString() : si.packageName;
            CharSequence serviceLabel = si.loadLabel(pm);
            e.serviceLabel = serviceLabel != null ? serviceLabel.toString() : "";
            try {
                e.icon = si.loadIcon(pm);
            } catch (Exception ignored) {
                e.icon = null;
            }
            e.categories = readCategories(context, si, metaName);
            byKey.put(key, e);
        }
    }

    /** Reads aid-group categories ("payment" / "other") from the service meta-data XML. */
    private static Set<String> readCategories(Context context, ServiceInfo si, String metaName) {
        Set<String> categories = new LinkedHashSet<>();
        if (si.metaData == null) return categories;
        int resId = si.metaData.getInt(metaName, 0);
        if (resId == 0) return categories;
        XmlResourceParser parser = null;
        try {
            Resources res = context.getPackageManager()
                    .getResourcesForApplication(si.applicationInfo);
            parser = res.getXml(resId);
            int event = parser.getEventType();
            while (event != XmlResourceParser.END_DOCUMENT) {
                if (event == XmlResourceParser.START_TAG
                        && "aid-group".equals(parser.getName())) {
                    String category = null;
                    for (int i = 0; i < parser.getAttributeCount(); i++) {
                        if ("category".equals(parser.getAttributeName(i))) {
                            category = parser.getAttributeValue(i);
                            break;
                        }
                    }
                    if (category != null && category.length() > 0) {
                        categories.add(category);
                    }
                }
                event = parser.next();
            }
        } catch (Exception ignored) {
            // Unknown categories: the entry lands in the "other" list.
        } finally {
            if (parser != null) parser.close();
        }
        return categories;
    }

    public static CardEmulation cardEmulation(Context context) {
        try {
            NfcAdapter adapter = NfcAdapter.getDefaultAdapter(context);
            if (adapter == null) return null;
            return CardEmulation.getInstance(adapter);
        } catch (Exception ex) {
            return null;
        }
    }

    public static boolean isDefault(Context context, ComponentName component) {
        CardEmulation ce = cardEmulation(context);
        if (ce == null || component == null) return false;
        try {
            return ce.isDefaultServiceForCategory(component, CardEmulation.CATEGORY_PAYMENT);
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Switches the default payment service. With direct switch on (rooted
     * phone), writes the system setting through su and verifies the result,
     * so no Default wallet screen appears. Otherwise, or if root fails,
     * opens Android's own change-default flow.
     */
    public static void requestSwitch(final Activity activity,
                                     final ComponentName component) {
        if (!Lang.directSwitch(activity)) {
            systemSwitch(activity, component);
            return;
        }
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = secureSettingsSwitch(activity, component)
                        || rootSwitch(activity, component);
                activity.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (ok) {
                            Toast.makeText(activity, Lang.t(activity,
                                    "اتغيّر الكارت الافتراضي",
                                    "Default card changed"),
                                    Toast.LENGTH_SHORT).show();
                            Features.onSwitched(activity, component);
                            activity.recreate();
                        } else {
                            Toast.makeText(activity, Lang.t(activity,
                                    "التغيير المباشر ما نفعش، هيفتح إعدادات النظام",
                                    "Direct switch failed, opening system settings"),
                                    Toast.LENGTH_LONG).show();
                            systemSwitch(activity, component);
                        }
                    }
                });
            }
        }).start();
    }

    /**
     * Direct switch without root: works when WRITE_SECURE_SETTINGS was
     * granted once via adb or Shizuku (pm grant). The grant survives reboot.
     */
    /** Direct switch attempt (granted permission first, then root). Blocking; call off the UI thread. */
    public static boolean tryDirectSwitch(Context context, ComponentName component) {
        return secureSettingsSwitch(context, component)
                || rootSwitch(context, component);
    }

    private static boolean secureSettingsSwitch(Context context, ComponentName component) {
        if (context.checkSelfPermission(
                android.Manifest.permission.WRITE_SECURE_SETTINGS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        try {
            boolean written = Settings.Secure.putString(context.getContentResolver(),
                    "nfc_payment_default_component", component.flattenToString());
            Thread.sleep(400);
            return written && isDefault(context, component);
        } catch (Exception ex) {
            return false;
        }
    }

    private static boolean rootSwitch(Context context, ComponentName component) {
        String flat = component.flattenToString();
        String pkg = component.getPackageName();
        String cmd = "settings put secure nfc_payment_default_component " + flat
                + "; cmd role add-role-holder --user 0 android.app.role.WALLET " + pkg;
        try {
            Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            int code = proc.waitFor();
            Thread.sleep(400);
            if (isDefault(context, component)) return true;
            return code == 0 && isDefault(context, component);
        } catch (Exception ex) {
            return false;
        }
    }

    private static void systemSwitch(Activity activity, ComponentName component) {
        Intent intent = new Intent(CardEmulation.ACTION_CHANGE_DEFAULT);
        intent.putExtra(CardEmulation.EXTRA_CATEGORY, CardEmulation.CATEGORY_PAYMENT);
        intent.putExtra(CardEmulation.EXTRA_SERVICE_COMPONENT, component);
        try {
            activity.startActivityForResult(intent, REQUEST_CHANGE_DEFAULT);
        } catch (Exception ex) {
            openSystemPaymentSettings(activity);
        }
    }

    public static void openSystemPaymentSettings(Activity activity) {
        try {
            activity.startActivity(new Intent(Settings.ACTION_NFC_PAYMENT_SETTINGS));
        } catch (Exception ex) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_NFC_SETTINGS));
            } catch (Exception ignored) {
                Toast.makeText(activity, Lang.t(activity,
                        "مش قادر أفتح إعدادات NFC في النظام",
                        "Could not open the system NFC settings"),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    public static String displayName(Context context, Entry e) {
        String alias = alias(context, e.key());
        if (alias != null && alias.length() > 0) return alias;
        return e.appLabel;
    }

    public static String alias(Context context, String key) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getString(key, null);
    }

    public static void setAlias(Context context, String key, String alias) {
        SharedPreferences.Editor editor =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        if (alias == null || alias.trim().length() == 0) {
            editor.remove(key);
        } else {
            editor.putString(key, alias.trim());
        }
        editor.apply();
    }

    // ---- Which cards appear on the front screen and in the widget ----

    private static final String SETTINGS_PREFS = "settings";
    private static final String KEY_HIDDEN = "hidden_cards";

    public static boolean isVisible(Context context, Entry e) {
        return !hiddenKeys(context).contains(e.key());
    }

    public static void setVisible(Context context, Entry e, boolean visible) {
        java.util.Set<String> hidden = new java.util.HashSet<>(hiddenKeys(context));
        if (visible) {
            hidden.remove(e.key());
        } else {
            hidden.add(e.key());
        }
        context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
                .edit().putStringSet(KEY_HIDDEN, hidden).apply();
    }

    private static java.util.Set<String> hiddenKeys(Context context) {
        java.util.Set<String> stored = context
                .getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
                .getStringSet(KEY_HIDDEN, null);
        return stored == null ? java.util.Collections.<String>emptySet() : stored;
    }

    /** Payment entries the user chose to show on the front screen / widget. */
    public static List<Entry> visiblePayment(Context context, Result result) {
        List<Entry> visible = new ArrayList<>();
        for (Entry e : result.payment) {
            if (isVisible(context, e)) visible.add(e);
        }
        Features.applyOrder(context, visible);
        return visible;
    }

    /** Non-payment NFC services the user chose to keep in the "other" section. */
    public static List<Entry> visibleOther(Context context, Result result) {
        List<Entry> visible = new ArrayList<>();
        for (Entry e : result.other) {
            if (isVisible(context, e)) visible.add(e);
        }
        return visible;
    }

    public static void updateWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        updateWidgetProvider(context, manager, PayWidgetProvider.class);
        updateWidgetProvider(context, manager, CycleWidgetProvider.class);
    }

    private static void updateWidgetProvider(Context context,
            AppWidgetManager manager, Class<?> provider) {
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, provider));
        if (ids == null || ids.length == 0) return;
        Intent intent = new Intent(context, provider);
        intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        context.sendBroadcast(intent);
    }
}
