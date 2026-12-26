package com.ammar.nfcpayswitcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/** Arabic / English UI strings, switchable in Settings (auto follows the phone). */
public final class Lang {

    private static final String PREFS = "settings";
    private static final String KEY_LANGUAGE = "language"; // auto | ar | en

    private Lang() {}

    public static String languageSetting(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, "auto");
    }

    public static void setLanguageSetting(Context context, String value) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_LANGUAGE, value).apply();
    }

    /** Direct switch via root instead of the system Default wallet screen. */
    public static boolean directSwitch(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean("direct_switch", true);
    }

    public static void setDirectSwitch(Context context, boolean value) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean("direct_switch", value).apply();
    }

    public static boolean isArabic(Context context) {
        String setting = languageSetting(context);
        if ("ar".equals(setting)) return true;
        if ("en".equals(setting)) return false;
        return "ar".equals(Locale.getDefault().getLanguage());
    }

    public static String t(Context context, String arabic, String english) {
        return isArabic(context) ? arabic : english;
    }
}
