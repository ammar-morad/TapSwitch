# TapSwitch

**By Ammar Morad**

[العربية](README.ar.md)

Switch your phone's NFC default payment card in one tap.

In Egypt, Google Wallet is not officially available and does not accept local cards, so every bank ships its own Pay app (CIB Pay, Telda, and others) and only one of them can be the phone's NFC default at a time. Changing it normally means digging through system settings. TapSwitch lists the payment services on your phone and switches the default directly.

## Features

- One-tap switching between bank Pay apps, with the current default clearly marked
- Direct switching without the system "Default wallet app" screen:
  - with root, or
  - without root after a one-time permission grant via ADB or Shizuku (steps are explained inside the app, under Settings → Switching)
  - otherwise it falls back to Android's own change-default flow
- Quick Settings tile for the control center, showing the current default card
- Home-screen widget listing your cards
- Accessibility shortcut: floating button that opens card selection (reads no screen content)
- Optional app lock: fingerprint, password, or none
- Choose which cards appear on the front screen and widget; rename a bank app after your card
- Arabic and English interface

TapSwitch never touches bank apps, card data, or payment credentials. It only changes which already-registered payment service Android treats as the NFC default. Selection is per bank app: if one app holds several cards, its own default-card setting still decides which card is charged.

## Direct switching without root

Grant the permission once; it survives reboot:

```bash
adb shell pm grant com.ammar.nfcpayswitcher android.permission.WRITE_SECURE_SETTINGS
```

Or run the same `pm grant ...` command from a Shizuku shell app such as aShell You. The in-app help buttons walk through both paths step by step.

## Build

Plain Java, no Gradle. You need a JDK and the Android SDK (build-tools 34, platform android-34):

```bash
export ANDROID_SDK_ROOT=/path/to/android-sdk
./build.sh TapSwitch.apk
```

The script creates a local signing key under `signing/` on first run and reuses it, so your builds install over each other.

## License

PolyForm Noncommercial License 1.0.0. Free for personal and other noncommercial use; commercial use is not permitted. See [LICENSE](LICENSE).
