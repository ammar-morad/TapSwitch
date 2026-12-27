package com.ammar.nfcpayswitcher;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Export/import of TapSwitch settings as one JSON file (via SAF).
 *  The app-lock password is never exported. */
public final class Backup {

    private Backup() {}

    public static String exportJson(Context context) throws Exception {
        JSONObject root = new JSONObject();
        root.put("app", "TapSwitch");
        root.put("backupVersion", 1);

        JSONObject aliases = new JSONObject();
        SharedPreferences aliasPrefs =
                context.getSharedPreferences("aliases", Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> e : aliasPrefs.getAll().entrySet()) {
            if (e.getValue() instanceof String) {
                aliases.put(e.getKey(), e.getValue());
            }
        }
        root.put("aliases", aliases);

        SharedPreferences settings =
                context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        JSONObject s = new JSONObject();
        JSONArray hidden = new JSONArray();
        Set<String> hiddenSet = settings.getStringSet("hidden_cards", null);
        if (hiddenSet != null) {
            for (String key : hiddenSet) hidden.put(key);
        }
        s.put("hidden_cards", hidden);
        s.put("card_order", settings.getString("card_order", ""));
        s.put("card_colors", settings.getString("card_colors", ""));
        s.put("primary_card", settings.getString("primary_card", ""));
        s.put("revert_minutes", settings.getInt("revert_minutes", 0));
        s.put("language", settings.getString("language", "auto"));
        s.put("direct_switch", settings.getBoolean("direct_switch", true));
        s.put("tile_cycle", settings.getBoolean("tile_cycle", true));
        s.put("ongoing_notification",
                settings.getBoolean("ongoing_notification", false));
        s.put("automation_enabled",
                settings.getBoolean("automation_enabled", false));
        s.put("explainer_seen", settings.getBoolean("explainer_seen", false));
        root.put("settings", s);

        root.put("update_notifications",
                settings.getBoolean("update_notifications", true));
        return root.toString(2);
    }

    /** Applies a backup; throws on anything that is not a TapSwitch backup. */
    public static void importJson(Context context, String json) throws Exception {
        JSONObject root = new JSONObject(json);
        if (!"TapSwitch".equals(root.optString("app"))) {
            throw new IllegalArgumentException("not a TapSwitch backup");
        }
        JSONObject aliases = root.optJSONObject("aliases");
        if (aliases != null) {
            SharedPreferences.Editor editor = context
                    .getSharedPreferences("aliases", Context.MODE_PRIVATE).edit();
            editor.clear();
            JSONArray names = aliases.names();
            if (names != null) {
                for (int i = 0; i < names.length(); i++) {
                    String key = names.getString(i);
                    editor.putString(key, aliases.optString(key));
                }
            }
            editor.apply();
        }
        JSONObject s = root.optJSONObject("settings");
        if (s != null) {
            SharedPreferences.Editor editor = context
                    .getSharedPreferences("settings", Context.MODE_PRIVATE).edit();
            JSONArray hidden = s.optJSONArray("hidden_cards");
            Set<String> hiddenSet = new HashSet<>();
            if (hidden != null) {
                for (int i = 0; i < hidden.length(); i++) {
                    hiddenSet.add(hidden.optString(i));
                }
            }
            editor.putStringSet("hidden_cards", hiddenSet);
            editor.putString("card_order", s.optString("card_order", ""));
            editor.putString("card_colors", s.optString("card_colors", ""));
            String primary = s.optString("primary_card", "");
            if (primary.length() > 0) editor.putString("primary_card", primary);
            else editor.remove("primary_card");
            editor.putInt("revert_minutes", s.optInt("revert_minutes", 0));
            editor.putString("language", s.optString("language", "auto"));
            editor.putBoolean("direct_switch", s.optBoolean("direct_switch", true));
            editor.putBoolean("tile_cycle", s.optBoolean("tile_cycle", true));
            editor.putBoolean("ongoing_notification",
                    s.optBoolean("ongoing_notification", false));
            editor.putBoolean("automation_enabled",
                    s.optBoolean("automation_enabled", false));
            editor.putBoolean("explainer_seen",
                    s.optBoolean("explainer_seen", false));
            editor.apply();
        }
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
                .putBoolean("update_notifications",
                        root.optBoolean("update_notifications", true))
                .apply();
        PaymentServices.updateWidgets(context);
        Features.requestTileUpdate(context);
        Features.refreshShortcuts(context);
        Features.refreshOngoingNotification(context);
        Features.rearmAutoRevert(context);
    }
}
