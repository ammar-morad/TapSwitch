package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.nfc.NfcAdapter;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout bottomBar;
    private android.widget.FrameLayout frame;
    private boolean lockShown = false;
    private boolean explainerShowing = false;
    private boolean updateChecked = false;
    private ComponentName pendingSwitch;

    private String t(String ar, String en) {
        return Lang.t(this, ar, en);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setDecorFitsSystemWindows(true);
        getWindow().setNavigationBarColor(Ui.BG);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutParams(new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        scroll.addView(root);
        frame = new android.widget.FrameLayout(this);
        frame.setBackgroundColor(Ui.BG);
        frame.addView(scroll, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.VERTICAL);
        bottomBar.setBackgroundColor(Ui.BG);
        int barPad = Ui.dp(this, 18);
        bottomBar.setPadding(barPad, Ui.dp(this, 10), barPad, Ui.dp(this, 18));
        android.widget.FrameLayout.LayoutParams barLp =
                new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        barLp.bottomMargin = Ui.dp(this, 14);
        frame.addView(bottomBar, barLp);
        frame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public android.view.WindowInsets onApplyWindowInsets(
                    View v, android.view.WindowInsets insets) {
                int pad = Ui.dp(MainActivity.this, 18);
                bottomBar.setPadding(pad, Ui.dp(MainActivity.this, 10), pad,
                        pad + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(frame);
        frame.requestApplyInsets();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AppLock.needsUnlock(this)) {
            showLock();
        } else {
            lockShown = false;
            setContentView(frame);
            refresh();
            Features.refreshShortcuts(this);
            Features.refreshOngoingNotification(this);
            if (!Features.explainerSeen(this) && !explainerShowing) {
                explainerShowing = true;
                Features.showExplainer(this);
            } else {
                Features.maybeWarnNfcOff(this);
                if (!updateChecked) {
                    updateChecked = true;
                    Updates.maybeCheck(this);
                }
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        AppLock.markBackgrounded();
    }

    private void showLock() {
        lockShown = true;
        Ui.applyDirection(this, frame);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 32);
        col.setPadding(pad, pad, pad, pad);

        android.widget.ImageView icon = new android.widget.ImageView(this);
        icon.setImageResource(R.drawable.ic_app_icon);
        LinearLayout.LayoutParams iconLp =
                new LinearLayout.LayoutParams(Ui.dp(this, 96), Ui.dp(this, 96));
        iconLp.gravity = Gravity.CENTER_HORIZONTAL;
        col.addView(icon, iconLp);

        TextView title = Ui.text(this, "TapSwitch", 26, true, Ui.INK);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, Ui.dp(this, 18), 0, 0);
        col.addView(title);

        boolean passwordMode = AppLock.PASSWORD.equals(AppLock.mode(this));
        TextView sub = Ui.text(this, passwordMode
                ? t("اكتب الباسورد عشان تفتح", "Enter the password to unlock")
                : t("افتح بالبصمة عشان تكمل", "Unlock with fingerprint to continue"),
                15, false, Ui.MUTED);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 24));
        col.addView(sub);

        final android.widget.EditText input = new android.widget.EditText(this);
        if (passwordMode) {
            input.setHint(t("الباسورد", "Password"));
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setGravity(Gravity.CENTER);
            input.setBackground(Ui.rounded(this, Color.WHITE, 14, Ui.BORDER, 1));
            input.setPadding(Ui.dp(this, 16), Ui.dp(this, 14),
                    Ui.dp(this, 16), Ui.dp(this, 14));
            col.addView(input, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            addSpace(col, 14);
        }

        LinearLayout unlockBtn = buttonContainer(Ui.BLUE,
                passwordMode ? t("فتح", "Unlock")
                        : t("افتح بالبصمة", "Unlock with fingerprint"),
                16, Color.WHITE);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 60));
        col.addView(unlockBtn, btnLp);
        unlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (AppLock.PASSWORD.equals(AppLock.mode(MainActivity.this))) {
                    if (AppLock.checkPassword(MainActivity.this,
                            input.getText().toString())) {
                        AppLock.markUnlocked();
                        recreate();
                    } else {
                        Toast.makeText(MainActivity.this,
                                t("الباسورد غلط", "Wrong password"),
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    promptFingerprint();
                }
            }
        });

        setContentView(col);
        if (!passwordMode) {
            col.post(new Runnable() {
                @Override public void run() { promptFingerprint(); }
            });
        }
    }

    private void promptFingerprint() {
        AppLock.promptBiometric(this, new AppLock.Callback() {
            @Override public void onSuccess() {
                AppLock.markUnlocked();
                recreate();
            }

            @Override public void onError(String message) {
                if (message != null && message.length() > 0 && lockShown) {
                    Toast.makeText(MainActivity.this, message,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void refresh() {
        Ui.applyDirection(this, root);
        root.removeAllViews();
        bottomBar.removeAllViews();
        Ui.applyDirection(this, bottomBar);
        TextView version = Ui.text(this, "By Ammar Morad · v2.8.1", 12, false, Ui.MUTED);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, 0, 0, Ui.dp(this, 6));
        bottomBar.addView(version);
        bottomBar.addView(bottomButtons());
        root.addView(buildHeader());

        LinearLayout sheet = Ui.sheet(this, Ui.BG);
        sheet.setPadding(Ui.dp(this, 18), Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 120));
        root.addView(sheet);

        NfcAdapter adapter = NfcAdapter.getDefaultAdapter(this);
        if (adapter == null) {
            sheet.addView(infoCard(t("الموبايل ده مفيهوش NFC", "This phone has no NFC"),
                    t("البرنامج محتاج موبايل فيه NFC عشان يبدل بين كروت الدفع.",
                            "This app needs an NFC phone to switch payment cards.")));
            return;
        }
        if (!adapter.isEnabled()) {
            LinearLayout warn = infoCard(t("NFC مقفول، الدفع مش هيشتغل",
                            "NFC is off, payment will not work"),
                    t("شغّل NFC قبل الدفع. تقدر تبدل الكارت الافتراضي وهو مقفول عادي.",
                            "Turn NFC on before paying. You can still switch the default card while it is off."));
            sheet.addView(warn);
            addSpace(sheet, 10);
            LinearLayout nfcBtn = buttonContainer(Ui.BLUE,
                    t("إعدادات NFC", "NFC settings"), 15, Color.WHITE);
            nfcBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        startActivity(new Intent(
                                android.provider.Settings.ACTION_NFC_SETTINGS));
                    } catch (Exception ignored) {}
                }
            });
            sheet.addView(nfcBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 56)));
            addSpace(sheet, 14);
        } else {
            sheet.addView(infoCard(t("اختر الكارت الافتراضي", "Select Default Card"),
                    t("اضغط على كارت لتعيينه الافتراضي للدفع بـ NFC.",
                            "Tap a card to make it the NFC default.")));
            addSpace(sheet, 20);
        }

        PaymentServices.Result result = PaymentServices.find(this);
        List<PaymentServices.Entry> visible = PaymentServices.visiblePayment(this, result);

        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_card,
                t("كروت الدفع", "Payment Cards"), null, visible.size(), null));
        addSpace(sheet, 12);

        if (result.payment.isEmpty()) {
            sheet.addView(emptyText(t(
                    "مفيش خدمة دفع NFC ظاهرة على الموبايل. لو تطبيق بنك عندك فيه Pay ومش ظاهر هنا، يبقى مش مسجل نفسه خدمة دفع في النظام.",
                    "No NFC payment service is visible on this phone. If a bank app with Pay is missing here, it has not registered itself as a payment service.")));
        } else if (visible.isEmpty()) {
            sheet.addView(emptyText(t(
                    "كل الكروت مخفية من الإعدادات. افتح الإعدادات واختار اللي يظهر هنا.",
                    "All cards are hidden in Settings. Open Settings and choose what shows here.")));
        } else {
            for (PaymentServices.Entry e : visible) {
                sheet.addView(paymentRow(e));
                addSpace(sheet, 10);
            }
        }

    }

    private View buildHeader() {
        HeaderView header = Ui.header(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        android.widget.ImageView appIcon = new android.widget.ImageView(this);
        appIcon.setImageResource(R.drawable.ic_app_icon);
        appIcon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56)));
        row.addView(appIcon);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
        TextView brand = Ui.text(this, "TapSwitch", 23, true, Color.WHITE);
        brand.setSingleLine(true);
        brand.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titles.addView(brand);
        TextView brandSub = Ui.text(this, t("اختر كارت الدفع الافتراضي",
                "Choose your default payment card"),
                13, false, Color.rgb(205, 225, 250));
        brandSub.setSingleLine(true);
        brandSub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titles.addView(brandSub);
        row.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(updatePill());
        View pillSpace = new View(this);
        pillSpace.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 10), 1));
        row.addView(pillSpace);

        android.widget.FrameLayout gearBox = Ui.iconBox(this, R.drawable.ic_gear,
                android.graphics.Color.argb(56, 255, 255, 255), 48, 26, 0);
        gearBox.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        View gear = gearBox;
        gear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        row.addView(gear);
        header.addView(row);
        return header;
    }


    /** Update button in the home header, beside the gear: current version
     *  and latest known version at a glance; tap checks now. */
    private View updatePill() {
        String current = "v" + Updates.currentVersion(this);
        String latest = Updates.latestKnown(this);
        boolean newer = Updates.updateAvailable(this);
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(Ui.rounded(this,
                newer ? Ui.GREEN : Color.argb(56, 255, 255, 255), 14, 0, 0));
        pill.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        pill.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        TextView top = Ui.text(this, current, 13, true, Color.WHITE);
        top.setGravity(Gravity.CENTER);
        top.setSingleLine(true);
        top.setIncludeFontPadding(false);
        pill.addView(top);
        String sub = latest == null
                ? t("دوس للتحقق", "tap to check")
                : newer ? t("في تحديث v" + latest, "update v" + latest)
                        : t("الأحدث v" + latest, "latest v" + latest);
        TextView bottom = Ui.text(this, sub, 11, false,
                newer ? Color.WHITE : Color.rgb(205, 225, 250));
        bottom.setGravity(Gravity.CENTER);
        bottom.setSingleLine(true);
        bottom.setIncludeFontPadding(false);
        pill.addView(bottom);
        pill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Toast.makeText(MainActivity.this,
                        t("بنتحقق من التحديثات…", "Checking for updates…"),
                        Toast.LENGTH_SHORT).show();
                Updates.check(MainActivity.this, true, new Runnable() {
                    @Override public void run() { refresh(); }
                });
            }
        });
        return pill;
    }

    private LinearLayout infoCard(String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(this, Ui.INFO_BG, 18, 0, 0));
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);

        android.widget.ImageView icon = new android.widget.ImageView(this);
        icon.setImageResource(R.drawable.ic_tap);
        icon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 54), Ui.dp(this, 54)));
        card.addView(icon);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(190, 212, 242));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                Math.max(1, Ui.dp(this, 1)), Ui.dp(this, 52));
        dlp.setMarginStart(Ui.dp(this, 14));
        dlp.setMarginEnd(Ui.dp(this, 14));
        divider.setLayoutParams(dlp);
        card.addView(divider);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, title, 17, true, Ui.INK));
        TextView bodyView = Ui.text(this, body, 13, false, Ui.MUTED);
        bodyView.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(bodyView);
        card.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private View paymentRow(final PaymentServices.Entry e) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Ui.dp(this, 14);
        row.setPadding(pad, pad, pad, pad);
        row.setBackground(Ui.rounded(this,
                e.isDefault ? Ui.GREEN_BG : Color.WHITE, 18,
                e.isDefault ? Ui.GREEN : Ui.BORDER, e.isDefault ? 2 : 1));

        row.addView(Ui.appIcon(this, e, 56));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 10), 0);
        texts.addView(Ui.text(this, PaymentServices.displayName(this, e),
                18, true, Ui.INK));
        String sub = e.appLabel;
        if (!e.enabled) {
            sub = sub + " · " + t("الخدمة مقفولة في التطبيق", "service disabled in its app");
        }
        texts.addView(Ui.text(this, sub, 13, false, Ui.MUTED));
        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int cardColor = Features.cardColor(this, e.key());
        if (cardColor != 0) {
            TextView dot = Ui.text(this, "●", 16, true, cardColor);
            row.addView(dot);
            addHSpace(row, 10);
        }
        if (e.isDefault) {
            row.addView(Ui.pill(this, "✓ " + t("الافتراضي", "Default"),
                    Ui.GREEN, Color.WHITE));
            addHSpace(row, 12);
        }
        row.addView(Ui.radioDot(this, e.isDefault));

        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (e.isDefault) {
                    Toast.makeText(MainActivity.this,
                            t("ده الافتراضي أصلًا", "Already the default"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                pendingSwitch = e.component;
                PaymentServices.requestSwitch(MainActivity.this, e.component);
            }
        });
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View v) {
                cardMenu(e);
                return true;
            }
        });
        return row;
    }

    /** Long-press menu: rename, or move the card up/down in the user's order. */
    private void cardMenu(final PaymentServices.Entry e) {
        final String[] items = {
                t("تسمية الكارت", "Rename card"),
                t("لون الكارت", "Card color"),
                t("تحريك لفوق", "Move up"),
                t("تحريك لتحت", "Move down")};
        new android.app.AlertDialog.Builder(this)
                .setTitle(PaymentServices.displayName(this, e))
                .setItems(items, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(
                            android.content.DialogInterface d, int which) {
                        if (which == 0) {
                            Ui.renameDialog(MainActivity.this, e, new Runnable() {
                                @Override public void run() { refresh(); }
                            });
                        } else if (which == 1) {
                            colorDialog(e);
                        } else {
                            moveCard(e, which == 2 ? -1 : 1);
                        }
                    }
                })
                .show();
    }

    private void colorDialog(final PaymentServices.Entry e) {
        String[] names = new String[Features.PALETTE.length + 1];
        names[0] = t("من غير لون", "No color");
        for (int i = 0; i < Features.PALETTE.length; i++) {
            names[i + 1] = "● " + (Lang.isArabic(this)
                    ? Features.PALETTE_AR[i] : Features.PALETTE_EN[i]);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(t("لون الكارت", "Card color"))
                .setItems(names, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(
                            android.content.DialogInterface d, int which) {
                        Features.setCardColor(MainActivity.this, e.key(),
                                which == 0 ? 0 : Features.PALETTE[which - 1]);
                        PaymentServices.updateWidgets(MainActivity.this);
                        Features.refreshOngoingNotification(MainActivity.this);
                        refresh();
                    }
                })
                .show();
    }

    private void moveCard(PaymentServices.Entry e, int delta) {
        PaymentServices.Result result = PaymentServices.find(this);
        List<PaymentServices.Entry> visible =
                PaymentServices.visiblePayment(this, result);
        int index = -1;
        for (int i = 0; i < visible.size(); i++) {
            if (visible.get(i).key().equals(e.key())) { index = i; break; }
        }
        int target = index + delta;
        if (index < 0 || target < 0 || target >= visible.size()) return;
        java.util.Collections.swap(visible, index, target);
        java.util.List<String> keys = new java.util.ArrayList<>();
        for (PaymentServices.Entry entry : visible) keys.add(entry.key());
        Features.setCardOrder(this, keys);
        PaymentServices.updateWidgets(this);
        Features.refreshShortcuts(this);
        refresh();
    }

    private View bottomButtons() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 72)));

        LinearLayout refreshBtn = buttonContainer(
                Color.rgb(226, 236, 250), "↻  " + t("تحديث", "Refresh"), 16, Ui.BLUE);
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refresh(); }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp1.setMarginEnd(Ui.dp(this, 12));
        row.addView(refreshBtn, lp1);

        LinearLayout systemBtn = buttonContainer(Ui.BLUE,
                t("إعدادات دفع النظام", "System Payment\nSettings"), 15, Color.WHITE);
        systemBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                PaymentServices.openSystemPaymentSettings(MainActivity.this);
            }
        });
        row.addView(systemBtn, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        return row;
    }

    /** Button as a container with the rounded background, text centered inside. */
    private LinearLayout buttonContainer(int bgColor, String label, int textSize, int textColor) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(Ui.rounded(this, bgColor, 18, 0, 0));
        box.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        TextView text = Ui.text(this, label, textSize, true, textColor);
        text.setGravity(Gravity.CENTER);
        text.setIncludeFontPadding(false);
        text.setLineSpacing(0, 1.05f);
        box.addView(text);
        return box;
    }

    private TextView emptyText(String value) {
        TextView tv = Ui.text(this, value, 15, false, Ui.MUTED);
        tv.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        int pad = Ui.dp(this, 16);
        tv.setPadding(pad, pad, pad, pad);
        return tv;
    }

    private void addSpace(LinearLayout parent, int dpValue) {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, dpValue)));
        parent.addView(space);
    }

    private void addHSpace(LinearLayout parent, int dpValue) {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, dpValue), 1));
        parent.addView(space);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PaymentServices.REQUEST_CHANGE_DEFAULT && pendingSwitch != null) {
            boolean now = PaymentServices.isDefault(this, pendingSwitch);
            Toast.makeText(this, now
                            ? t("بقى هو الدفع الافتراضي", "It is now the payment default")
                            : t("الافتراضي ما اتغيرش", "The default did not change"),
                    Toast.LENGTH_SHORT).show();
            if (now) Features.onSwitched(this, pendingSwitch);
            pendingSwitch = null;
        }
    }
}
