# TapSwitch

**By Ammar Morad**

[العربية](README.ar.md)

Switch your phone's NFC default payment card in one tap.

> ## ⚠️ TapSwitch is not a Google Wallet replacement
>
> **TapSwitch does not add a card, does not store card data, and does not pay by itself.**
>
> Your card is added and activated inside its own bank app (CIB Pay, Telda, etc.), and the payment itself is made by that bank app. TapSwitch does exactly one thing: **it chooses which bank app is the NFC default**, instead of you digging through system settings every time.
>
> So if you have two cards from two different banks, each activated in its bank app, TapSwitch switches between them in one tap. And if you have no bank app with an activated card, TapSwitch cannot create one out of thin air.


<p><img src="screenshots/main.jpg" width="300" alt="TapSwitch main screen"> <img src="screenshots/settings.jpg" width="300" alt="TapSwitch settings"></p>

## How it works

1. Add and activate your card inside its bank app first (that is the bank's step, not TapSwitch's).
2. Open TapSwitch; it lists the payment apps already on your phone.
3. Tap the one you want as default. Done: that is the one charged when you tap your phone on a payment terminal.

## FAQ

**Is TapSwitch a Google Wallet alternative?**
No. Google Wallet stores the card itself and pays with it. TapSwitch stores no card and makes no payment; it is just a switch between the bank apps you already have.

**Do I enter my card number into TapSwitch?**
No, never. There is nowhere in the app to enter a card number, it asks for no banking data. Its only internet use is checking GitHub once a day for a new TapSwitch version (can be turned off in Settings); it sends no data about you or your cards.

**I have two cards in the same bank app. How do I switch between them?**
Use the "default card" setting inside that bank app. TapSwitch switches between different bank apps, not between cards inside one app.

In Egypt, Google Wallet is not officially available and does not accept local cards, so every bank ships its own Pay app (CIB Pay, Telda, and others) and only one of them can be the phone's NFC default at a time. Changing it normally means digging through system settings. TapSwitch lists the payment services on your phone and switches the default directly.

## Features

- Accordion Settings: short page that stays short as settings grow; sections (Cards, App lock, Shortcuts, Notifications, Automation, Backup & History, Updates, About) expand in place, one at a time, each saying what is inside
- Language selector always visible at the top of Settings (Auto / عربي / English), so anyone can find it
- Update button on the home screen beside the Settings gear, showing your version and the latest version; tap to check now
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
- Auto-revert to a primary card after 1/5/15/30 minutes
- Control-center tile tap cycles to the next card directly (or opens the app, your choice)
- Launcher shortcuts: long-press the app icon to switch to a card
- Optional ongoing notification with the current default and a next-card button
- Reorder cards (long-press a card); order applies everywhere
- Update notifications from GitHub releases (the app's only internet use; can be turned off), with an Updates section near the end of Settings
- Small 1x1 widget: current card, tap to cycle to the next
- NFC-off warning so you notice before the terminal does
- Switch history (latest 50, local only) in Settings
- Export/import all settings as one JSON file (lock password never exported)
- Automation/Tasker broadcast command (off by default; see below)
- Per-card color (long-press a card), shown on screen, widgets and confirmation
- Arabic and English interface

TapSwitch never touches bank apps, card data, or payment credentials. It only changes which already-registered payment service Android treats as the NFC default. Selection is per bank app: if one app holds several cards, its own default-card setting still decides which card is charged.

## Automation / Tasker

Off by default (Settings -> Automation & Tasker), because any app can send this broadcast. When enabled, send:

- Action: `com.ammar.nfcpayswitcher.SWITCH`
- Target: Broadcast Receiver
- Extras: `card:CIB` (card name as shown, bank app label, or package) **or** `next:true`

In Tasker: Action -> System -> Send Intent, fill the action, set Target to Broadcast Receiver, and add the extra. Direct switching must work (root or the granted permission below); the result arrives as a notification.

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
