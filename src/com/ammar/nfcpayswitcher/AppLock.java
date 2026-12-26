package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/** Optional app lock: none, fingerprint, or password. */
public final class AppLock {

    public static final String NONE = "none";
    public static final String BIOMETRIC = "biometric";
    public static final String PASSWORD = "password";

    private static final String PREFS = "settings";
    private static boolean unlocked = false;
    private static long backgroundedAt = 0;

    private AppLock() {}

    public static String mode(Context context) {
        return prefs(context).getString("app_lock", NONE);
    }

    public static void setMode(Context context, String mode) {
        prefs(context).edit().putString("app_lock", mode).apply();
    }

    public static boolean needsUnlock(Context context) {
        if (NONE.equals(mode(context))) return false;
        if (!unlocked) return true;
        // Relock after a minute in the background.
        return backgroundedAt > 0
                && System.currentTimeMillis() - backgroundedAt > 60_000;
    }

    public static void markUnlocked() {
        unlocked = true;
        backgroundedAt = 0;
    }

    public static void markBackgrounded() {
        if (unlocked) backgroundedAt = System.currentTimeMillis();
    }

    // ---- Password (salted SHA-256, never stored in plain text) ----

    public static boolean hasPassword(Context context) {
        return prefs(context).contains("lock_hash");
    }

    public static void setPassword(Context context, String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        prefs(context).edit()
                .putString("lock_salt", hex(salt))
                .putString("lock_hash", hash(salt, password))
                .apply();
    }

    public static boolean checkPassword(Context context, String password) {
        String saltHex = prefs(context).getString("lock_salt", null);
        String expected = prefs(context).getString("lock_hash", null);
        if (saltHex == null || expected == null || password == null) return false;
        return expected.equals(hash(unhex(saltHex), password));
    }

    private static String hash(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return hex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            return "";
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static byte[] unhex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    // ---- Biometric ----

    public static boolean biometricAvailable(Context context) {
        if (Build.VERSION.SDK_INT < 30) return false;
        BiometricManager bm = context.getSystemService(BiometricManager.class);
        if (bm == null) return false;
        return bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                == BiometricManager.BIOMETRIC_SUCCESS;
    }

    public interface Callback {
        void onSuccess();
        void onError(String message);
    }

    public static void promptBiometric(final Activity activity, final Callback cb) {
        if (Build.VERSION.SDK_INT < 28) {
            cb.onError("");
            return;
        }
        BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                .setTitle("TapSwitch")
                .setSubtitle(Lang.t(activity, "افتح بالبصمة", "Unlock with fingerprint"))
                .setNegativeButton(Lang.t(activity, "إلغاء", "Cancel"),
                        activity.getMainExecutor(),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {}
                        })
                .build();
        prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        cb.onSuccess();
                    }

                    @Override public void onAuthenticationError(int code, CharSequence msg) {
                        cb.onError(msg == null ? "" : msg.toString());
                    }
                });
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
