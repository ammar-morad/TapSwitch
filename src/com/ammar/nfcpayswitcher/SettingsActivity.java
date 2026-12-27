package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    private LinearLayout root;

    private String t(String ar, String en) {
        return Lang.t(this, ar, en);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        scroll.addView(root);
        setContentView(scroll);
        build();
    }

    private int page = 0; // 0 home, 1..7 categories

    private String[] pageTitles() {
        return new String[]{
                t("الإعدادات", "Settings"),
                t("عام", "General"),
                t("الكروت والافتراضي", "Cards & Default"),
                t("الاختصارات", "Shortcuts"),
                t("الأتمتة", "Automation"),
                t("الإشعارات", "Notifications"),
                t("النسخ والسجل", "Backup & History"),
                t("عن TapSwitch", "About TapSwitch")};
    }

    @Override
    public void onBackPressed() {
        if (page != 0) {
            page = 0;
            build();
        } else {
            super.onBackPressed();
        }
    }

    private void build() {
        Ui.applyDirection(this, root);
        root.removeAllViews();
        root.addView(buildHeader());
        LinearLayout sheet = Ui.sheet(this, Color.WHITE);
        root.addView(sheet);
        if (page == 0) {
            buildHome(sheet);
            return;
        }
        switch (page) {
            case 1: buildGeneral(sheet); break;
            case 2: buildCards(sheet); break;
            case 3: buildShortcuts(sheet); break;
            case 4: buildAutomation(sheet); break;
            case 5: buildNotifications(sheet); break;
            case 6: buildBackupHistory(sheet); break;
            default: buildAbout(sheet); break;
        }
    }

    private void buildHome(LinearLayout sheet) {
        int[] icons = {R.drawable.ic_gear, R.drawable.ic_card, R.drawable.ic_grid,
                R.drawable.ic_nfc, R.drawable.ic_info, R.drawable.ic_layers,
                R.drawable.ic_info};
        String[] subs = {
                t("اللغة وقفل البرنامج", "Language and app lock"),
                t("الكروت الظاهرة والأساسي وطريقة التغيير", "Visible cards, primary and switching"),
                t("مركز التحكم والزرار العائم واختصارات اللانشر", "Control center, floating button, launcher"),
                t("أوامر Tasker والأتمتة", "Tasker and automation commands"),
                t("الإشعار الثابت وإشعارات التحديث", "Ongoing card status and update alerts"),
                t("تصدير واستيراد الإعدادات وسجل التبديلات", "Export/import settings and switch history"),
                t("النسخة 2.7 · By Ammar Morad", "Version 2.7 · By Ammar Morad")};
        String[] titles = pageTitles();
        for (int i = 1; i <= 7; i++) {
            if (i > 1) addSpace(sheet, 9);
            sheet.addView(categoryRow(icons[i - 1], titles[i], subs[i - 1], i));
            if (i == 2) {
                View mini = currentDefaultMini();
                if (mini != null) {
                    addSpace(sheet, 6);
                    sheet.addView(mini);
                }
            }
        }
    }

    private View categoryRow(int icon, String title, String subtitle, final int target) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        row.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 66)));
        // Blue circle icon
        android.widget.FrameLayout circle = new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(Ui.BLUE);
        circle.setBackground(bg);
        circle.setLayoutParams(new LinearLayout.LayoutParams(
                Ui.dp(this, 46), Ui.dp(this, 46)));
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setColorFilter(Color.WHITE);
        circle.addView(iv, new android.widget.FrameLayout.LayoutParams(
                Ui.dp(this, 25), Ui.dp(this, 25), Gravity.CENTER));
        row.addView(circle);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 8), 0);
        TextView titleView = Ui.text(this, title, 17, true, Ui.INK);
        titleView.setSingleLine(true);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(titleView);
        TextView sub = Ui.text(this, subtitle, 13, false, Ui.MUTED);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        sub.setPadding(0, Ui.dp(this, 2), 0, 0);
        texts.addView(sub);
        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = Ui.text(this, Lang.isArabic(this) ? "‹" : "›",
                24, true, Ui.MUTED);
        chevron.setGravity(Gravity.CENTER);
        chevron.setTextDirection(View.TEXT_DIRECTION_LTR);
        row.addView(chevron);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                page = target;
                build();
            }
        });
        return row;
    }

    private View currentDefaultMini() {
        try {
            PaymentServices.Result result = PaymentServices.find(this);
            for (PaymentServices.Entry e : result.payment) {
                if (!e.isDefault) continue;
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(Ui.rounded(this, Ui.GREEN_BG, 16, 0, 0));
                row.setPadding(Ui.dp(this, 14), Ui.dp(this, 8),
                        Ui.dp(this, 14), Ui.dp(this, 8));
                row.addView(Ui.appIcon(this, e, 40));
                LinearLayout texts = new LinearLayout(this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
                texts.addView(Ui.text(this, PaymentServices.displayName(this, e),
                        16, true, Ui.INK));
                texts.addView(Ui.text(this,
                        e.appLabel + " · " + t("الافتراضي الآن", "Default now"),
                        12, false, Ui.MUTED));
                row.addView(texts, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView check = Ui.text(this, "✓", 18, true, Color.WHITE);
                check.setGravity(Gravity.CENTER);
                android.graphics.drawable.GradientDrawable bg =
                        new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                bg.setColor(Ui.GREEN);
                check.setBackground(bg);
                check.setLayoutParams(new LinearLayout.LayoutParams(
                        Ui.dp(this, 30), Ui.dp(this, 30)));
                row.addView(check);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        page = 2;
                        build();
                    }
                });
                return row;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void buildGeneral(LinearLayout sheet) {
        // ---- Language ----
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_globe,
                t("اللغة", "Language"), null, -1, null));
        addSpace(sheet, 14);
        sheet.addView(languageSegmented());
        addSpace(sheet, 26);

        // ---- Optional app lock ----
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_nfc,
                t("قفل البرنامج", "App Lock"),
                t("اختياري: لما البرنامج يفتح يطلب بصمة أو باسورد، أو يفتح على طول.",
                  "Optional: ask for fingerprint or password on open, or open directly."),
                -1, null));
        addSpace(sheet, 14);
        sheet.addView(lockSegmented());
        addSpace(sheet, 26);
    }

    private void buildCards(LinearLayout sheet) {
        // ---- Which cards show on the front screen ----
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_layers,
                t("الكروت اللي تظهر في الواجهة", "Cards Shown on the Front Screen"),
                t("اختار الكروت اللي تظهر في شاشة البرنامج والـ Widget.",
                        "Choose which cards appear on the main screen and in the widget."),
                -1, null));
        addSpace(sheet, 14);
        sheet.addView(infoBox(t(
                "إخفاء كارت بيشيله من القائمة بس. الدفع مش هيتأثر لو هو الافتراضي.",
                "Hiding a card removes it from the list only. Payment is not affected if it is the default.")));
        addSpace(sheet, 16);

        PaymentServices.Result result = PaymentServices.find(this);
        // Dedupe: same package + labels shown once; toggle applies to all copies.
        java.util.Map<String, java.util.List<PaymentServices.Entry>> groups =
                new java.util.LinkedHashMap<>();
        for (PaymentServices.Entry e : result.payment) {
            String groupKey = e.component.getPackageName() + "|"
                    + e.appLabel + "|" + e.serviceLabel;
            java.util.List<PaymentServices.Entry> group = groups.get(groupKey);
            if (group == null) {
                group = new java.util.ArrayList<>();
                groups.put(groupKey, group);
            }
            group.add(e);
        }
        if (result.payment.isEmpty()) {
            sheet.addView(Ui.text(this, t("مفيش خدمة دفع ظاهرة على الموبايل.",
                    "No payment service is visible on this phone."),
                    15, false, Ui.MUTED));
        } else {
            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
            container.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
            boolean first = true;
            for (java.util.List<PaymentServices.Entry> group : groups.values()) {
                if (!first) container.addView(Ui.divider(this));
                container.addView(cardRow(group.get(0), true, group));
                first = false;
            }
            sheet.addView(container);
        }

        TextView hint = Ui.text(this, t(
                "ضغطة طويلة على أي كارت لتسميته باسم تعرفه.",
                "Long-press a card to name it."),
                12, false, Ui.MUTED);
        hint.setPadding(Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4), 0);
        sheet.addView(hint);

        // ---- Auto-revert to primary card ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_card,
                t("الرجوع التلقائي", "Auto-revert"),
                t("لو بدّلت لكارت تاني، يرجع لوحده للكارت الأساسي بعد المدة.",
                  "After switching away, return to your primary card automatically."),
                -1, null));
        addSpace(sheet, 12);
        sheet.addView(primaryPicker(result));
        addSpace(sheet, 10);
        sheet.addView(revertDurationSegmented());

        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_card,
                t("طريقة التغيير", "Switching"), "", -1, null));
        addSpace(sheet, 12);
        sheet.addView(directCard());
        addSpace(sheet, 10);
        sheet.addView(helpButtons());
    }

    private void buildShortcuts(LinearLayout sheet) {
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_nfc,
                t("اختصار مركز التحكم", "Control Center Shortcut"), "", -1, null));
        addSpace(sheet, 12);
        sheet.addView(tileCard());
        addSpace(sheet, 10);
        sheet.addView(tileActionSegmented());

        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_nfc,
                t("اختصار إمكانية الوصول", "Accessibility Shortcut"), "", -1, null));
        addSpace(sheet, 12);
        sheet.addView(accessibilityCard());

        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_grid,
                t("اختصارات اللانشر", "Launcher shortcuts"), "", -1, null));
        addSpace(sheet, 12);
        sheet.addView(infoBox(t(
                "ضغطة طويلة على أيقونة TapSwitch في اللانشر بتطلع كروتك الظاهرة، والضغطة على أي كارت تخليه الافتراضي على طول.",
                "Long-press the TapSwitch icon in your launcher to see your visible cards; tapping one makes it the default instantly.")));
    }

    private void buildAutomation(LinearLayout sheet) {
        // ---- Automation / Tasker ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_nfc,
                t("الأتمتة وTasker", "Automation & Tasker"),
                t("مقفولة افتراضيًا لأن أي برنامج يقدر يبعت أمر التبديل. فعّلها بس لو هتستخدمها.",
                  "Off by default because any app can send the switch command. Enable only if you use it."),
                -1, null));
        addSpace(sheet, 12);
        sheet.addView(toggleCard(
                t("السماح بأوامر الأتمتة", "Allow automation commands"),
                t("Tasker أو غيره يبدّل الكارت بأمر Broadcast.",
                  "Tasker or similar can switch the card with a broadcast intent."),
                Features.automationEnabled(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                        Features.setAutomationEnabled(SettingsActivity.this, checked);
                    }
                }));
        addSpace(sheet, 10);
        sheet.addView(actionButton(t("شرح إعداد Tasker", "Tasker setup help"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { automationHelp(); }
                }));
    }

    private void buildNotifications(LinearLayout sheet) {
        // ---- Ongoing notification ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_info,
                t("إشعار ثابت", "Ongoing notification"), "", -1, null));
        addSpace(sheet, 12);
        sheet.addView(toggleCard(
                t("إشعار بالكارت الافتراضي", "Default card notification"),
                t("إشعار ثابت بيوريك الافتراضي الحالي وفيه زرار للكارت اللي بعده.",
                  "A permanent notification showing the current default, with a next-card button."),
                Features.ongoingNotification(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                        Features.setOngoingNotification(SettingsActivity.this, checked);
                        if (checked) requestNotificationPermission();
                        Features.refreshOngoingNotification(SettingsActivity.this);
                    }
                }));

        // ---- Updates ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_globe,
                t("التحديثات", "Updates"),
                t("البرنامج بيستخدم النت لحاجة واحدة بس: التحقق من نسخة جديدة على GitHub. مبيبعتش أي بيانات عنك أو عن كروتك.",
                  "The app uses the internet for one thing only: checking GitHub for a new version. It sends no data about you or your cards."),
                -1, null));
        addSpace(sheet, 12);
        sheet.addView(toggleCard(
                t("إشعارات التحديث", "Update notifications"),
                t("يتحقق مرة واحدة في اليوم لما البرنامج يفتح، ويعلمك لو نزلت نسخة جديدة.",
                  "Checks once a day when the app opens and tells you about new versions."),
                Updates.enabled(this),
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                        Updates.setEnabled(SettingsActivity.this, checked);
                        if (checked) requestNotificationPermission();
                    }
                }));
        addSpace(sheet, 10);
        TextView checkBtn = Ui.text(this,
                t("التحقق من التحديثات دلوقتي", "Check for updates now"),
                15, true, Ui.BLUE);
        checkBtn.setGravity(Gravity.CENTER);
        checkBtn.setIncludeFontPadding(false);
        checkBtn.setBackground(Ui.rounded(this, Color.rgb(226, 236, 250), 14, 0, 0));
        checkBtn.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Updates.check(SettingsActivity.this, true);
            }
        });
        sheet.addView(checkBtn);
    }

    private void buildBackupHistory(LinearLayout sheet) {
        // ---- Switch history ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_layers,
                t("سجل التبديلات", "Switch history"),
                t("آخر تبديلاتك بالوقت، محفوظة على موبايلك بس.",
                  "Your latest switches with times, stored only on your phone."),
                -1, null));
        addSpace(sheet, 12);
        sheet.addView(actionButton(t("عرض السجل", "View history"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { historyDialog(); }
                }));

        // ---- Backup export/import ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_info,
                t("نسخة احتياطية للإعدادات", "Settings backup"),
                t("ملف واحد فيه أسماء الكروت والترتيب والألوان والإعدادات. باسورد القفل مش بيتصدّر.",
                  "One file with card names, order, colors and settings. The lock password is never exported."),
                -1, null));
        addSpace(sheet, 12);
        LinearLayout backupRow = new LinearLayout(this);
        backupRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView exportBtn = actionButton(t("تصدير", "Export"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { exportBackup(); }
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.setMarginEnd(Ui.dp(this, 10));
        backupRow.addView(exportBtn, blp);
        backupRow.addView(actionButton(t("استيراد", "Import"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { importBackup(); }
                }), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(backupRow);
    }

    private void buildAbout(LinearLayout sheet) {
        // ---- About / explainer ----
        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_info,
                t("عن TapSwitch", "About TapSwitch"), "", -1, null));
        addSpace(sheet, 12);
        TextView aboutBtn = Ui.text(this,
                t("TapSwitch بيعمل إيه؟", "What does TapSwitch do?"),
                15, true, Ui.BLUE);
        aboutBtn.setGravity(Gravity.CENTER);
        aboutBtn.setIncludeFontPadding(false);
        aboutBtn.setBackground(Ui.rounded(this, Color.rgb(226, 236, 250), 14, 0, 0));
        aboutBtn.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        aboutBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Features.showExplainer(SettingsActivity.this);
            }
        });
        sheet.addView(aboutBtn);

        addSpace(sheet, 10);
        sheet.addView(actionButton("GitHub · ammar-morad/TapSwitch",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try {
                            startActivity(new android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(
                                            "https://github.com/ammar-morad/TapSwitch")));
                        } catch (Exception ignored) {
                        }
                    }
                }));
        TextView credit = Ui.text(this, "TapSwitch · By Ammar Morad · v2.7",
                12, false, Ui.MUTED);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, Ui.dp(this, 22), 0, 0);
        sheet.addView(credit);
    }

    private View buildHeader() {
        HeaderView header = Ui.header(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = Ui.headerButton(this, Lang.isArabic(this) ? "→" : "←");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onBackPressed(); }
        });
        row.addView(back);

        TextView title = Ui.text(this, pageTitles()[page], 23, true, Color.WHITE);
        title.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0);
        row.addView(title);
        header.addView(row);
        return header;
    }

    private View languageSegmented() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setBackground(Ui.rounded(this, Color.WHITE, 16, Ui.BORDER, 1));
        wrap.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));

        final String[] values = {"auto", "ar", "en"};
        String[] labels = {"✦ " + t("تلقائي", "Auto"), "العربية", "English"};
        String current = Lang.languageSetting(this);
        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            boolean selected = value.equals(current);
            TextView segment = Ui.text(this,
                    (selected ? "✓ " : "") + labels[i],
                    15, selected, selected ? Color.WHITE : Ui.INK);
            segment.setGravity(Gravity.CENTER);
            if (selected) {
                segment.setBackground(Ui.rounded(this, Ui.BLUE, 13, 0, 0));
            }
            segment.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            segment.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Lang.setLanguageSetting(SettingsActivity.this, value);
                    PaymentServices.updateWidgets(SettingsActivity.this);
                    build();
                }
            });
            wrap.addView(segment, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return wrap;
    }

    private View lockSegmented() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setBackground(Ui.rounded(this, Color.WHITE, 16, Ui.BORDER, 1));
        wrap.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));

        final String[] values = {AppLock.NONE, AppLock.BIOMETRIC, AppLock.PASSWORD};
        String[] labels = {t("من غير", "None"), t("بصمة", "Fingerprint"),
                t("باسورد", "Password")};
        String current = AppLock.mode(this);
        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            boolean selected = value.equals(current);
            TextView segment = Ui.text(this,
                    (selected ? "✓ " : "") + labels[i],
                    15, selected, selected ? Color.WHITE : Ui.INK);
            segment.setGravity(Gravity.CENTER);
            if (selected) {
                segment.setBackground(Ui.rounded(this, Ui.BLUE, 13, 0, 0));
            }
            segment.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            segment.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { chooseLock(value); }
            });
            wrap.addView(segment, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return wrap;
    }

    private void chooseLock(String value) {
        if (AppLock.BIOMETRIC.equals(value)
                && !AppLock.biometricAvailable(this)) {
            Toast.makeText(this,
                    t("مفيش بصمة متسجلة على الموبايل ده",
                      "No fingerprint is enrolled on this phone"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (AppLock.PASSWORD.equals(value)) {
            passwordDialog();
            return;
        }
        AppLock.setMode(this, value);
        AppLock.markUnlocked();
        build();
    }

    private void passwordDialog() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 20);
        col.setPadding(pad, pad, pad, 0);
        final android.widget.EditText first = new android.widget.EditText(this);
        first.setHint(t("الباسورد الجديد", "New password"));
        first.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        col.addView(first);
        final android.widget.EditText second = new android.widget.EditText(this);
        second.setHint(t("اكتبه تاني", "Type it again"));
        second.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        col.addView(second);

        new android.app.AlertDialog.Builder(this)
                .setTitle(t("قفل بباسورد", "Password lock"))
                .setView(col)
                .setPositiveButton(t("حفظ", "Save"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                String a = first.getText().toString();
                                String b = second.getText().toString();
                                if (a.length() < 4) {
                                    Toast.makeText(SettingsActivity.this,
                                            t("الباسورد قصير، 4 حروف على الأقل",
                                              "Password too short, at least 4 characters"),
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }
                                if (!a.equals(b)) {
                                    Toast.makeText(SettingsActivity.this,
                                            t("الباسوردين مش زي بعض",
                                              "The passwords do not match"),
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }
                                AppLock.setPassword(SettingsActivity.this, a);
                                AppLock.setMode(SettingsActivity.this, AppLock.PASSWORD);
                                AppLock.markUnlocked();
                                build();
                            }
                        })
                .setNegativeButton(t("إلغاء", "Cancel"), null)
                .show();
    }

    private View infoBox(String body) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(Ui.rounded(this, Ui.INFO_BG, 16, 0, 0));
        int pad = Ui.dp(this, 14);
        box.setPadding(pad, pad, pad, pad);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_info);
        icon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26)));
        box.addView(icon);
        TextView text = Ui.text(this, body, 13, false, Ui.INK);
        text.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        box.addView(text, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return box;
    }

    private View cardRow(final PaymentServices.Entry e, boolean isPayment,
            final java.util.List<PaymentServices.Entry> group) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Ui.dp(this, 10);
        row.setPadding(padH, Ui.dp(this, 12), padH, Ui.dp(this, 12));
        if (e.isDefault) {
            row.setBackground(Ui.rounded(this, Ui.GREEN_BG, 14, 0, 0));
        }
        row.addView(Ui.appIcon(this, e, 52));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 10), 0);
        texts.addView(Ui.text(this,
                isPayment ? PaymentServices.displayName(this, e) : e.appLabel,
                17, true, Ui.INK));
        String sub = e.appLabel;
        if (e.isDefault) sub = sub + " · " + t("الافتراضي الآن", "Default now");
        texts.addView(Ui.text(this, sub, 13, false, Ui.MUTED));
        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Switch toggle = new Switch(this);
        toggle.setChecked(PaymentServices.isVisible(this, e));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Ui.BLUE, Color.rgb(203, 213, 225)}));
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                for (PaymentServices.Entry member : group) {
                    PaymentServices.setVisible(SettingsActivity.this, member, checked);
                }
                PaymentServices.updateWidgets(SettingsActivity.this);
                Features.refreshShortcuts(SettingsActivity.this);
            }
        });
        row.addView(toggle);

        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                toggle.setChecked(!toggle.isChecked());
            }
        });
        if (isPayment) {
            row.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    Ui.renameDialog(SettingsActivity.this, e, new Runnable() {
                        @Override public void run() { build(); }
                    });
                    return true;
                }
            });
        }
        return row;
    }

    /** Toggle: direct root switch vs the system Default wallet screen. */
    private View directCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        card.addView(Ui.iconBox(this, R.drawable.ic_card,
                Color.rgb(226, 236, 250), 48, 28, Ui.BLUE));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        titles.addView(Ui.text(this,
                t("تغيير مباشر", "Direct switch"), 16, true, Ui.INK));
        TextView sub = Ui.text(this,
                t("يغيّر الكارت على طول، من غير شاشة Default wallet app. بيشتغل بالروت، أو من غير روت لو اديته الصلاحية مرة واحدة بـ adb أو Shizuku.",
                  "Changes the card instantly, no Default wallet screen. Works with root, or without root after a one-time adb/Shizuku grant."),
                13, false, Ui.MUTED);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        titles.addView(sub);
        card.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final Switch toggle = new Switch(this);
        toggle.setChecked(Lang.directSwitch(this));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Ui.BLUE, Color.rgb(203, 213, 225)}));
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                Lang.setDirectSwitch(SettingsActivity.this, checked);
            }
        });
        card.addView(toggle);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                toggle.setChecked(!toggle.isChecked());
            }
        });
        return card;
    }

    /** Two help buttons under the direct-switch box: Shizuku and ADB. */
    private View helpButtons() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {t("شرح Shizuku", "Shizuku help"),
                t("شرح ADB", "ADB help")};
        for (int i = 0; i < 2; i++) {
            final boolean shizuku = i == 0;
            TextView btn = Ui.text(this, labels[i], 15, true, Ui.BLUE);
            btn.setGravity(Gravity.CENTER);
            btn.setIncludeFontPadding(false);
            btn.setBackground(Ui.rounded(this, Color.rgb(226, 236, 250), 14, 0, 0));
            btn.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
            btn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { helpDialog(shizuku); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i == 0) lp.setMarginEnd(Ui.dp(this, 10));
            row.addView(btn, lp);
        }
        return row;
    }

    private void helpDialog(boolean shizuku) {
        final String command = shizuku
                ? "pm grant com.ammar.nfcpayswitcher android.permission.WRITE_SECURE_SETTINGS"
                : "adb shell pm grant com.ammar.nfcpayswitcher android.permission.WRITE_SECURE_SETTINGS";
        String body;
        if (shizuku) {
            body = t(
                "من غير روت ومن غير كمبيوتر، مرة واحدة بس:\n\n"
                + "1. نزّل Shizuku من متجر Play.\n"
                + "2. شغّله من جوه البرنامج بخيار Wireless debugging واعمل Pairing بالكود اللي هيظهر.\n"
                + "3. نزّل aShell You من متجر Play واديله صلاحية Shizuku لما يطلبها.\n"
                + "4. في aShell You اكتب الأمر ده ودوس تنفيذ:\n\n"
                + command + "\n\n"
                + "بعدها التغيير المباشر هيشتغل على طول، والصلاحية بتفضل حتى بعد Restart. Shizuku نفسه مش لازم يفضل شغال بعد المنح.",
                "No root and no computer, one time only:\n\n"
                + "1. Install Shizuku from the Play Store.\n"
                + "2. Start it inside the app with Wireless debugging and pair with the code shown.\n"
                + "3. Install aShell You from the Play Store and grant it Shizuku permission when asked.\n"
                + "4. In aShell You, run this command:\n\n"
                + command + "\n\n"
                + "Direct switching then works instantly, and the grant survives reboot. Shizuku does not need to keep running after the grant.");
        } else {
            body = t(
                "من الكمبيوتر، مرة واحدة بس:\n\n"
                + "1. فعّل Developer options في الموبايل: الإعدادات، حول الهاتف، ودوس على Build number سبع مرات.\n"
                + "2. من Developer options فعّل USB debugging.\n"
                + "3. وصّل الموبايل بالكمبيوتر بكابل ووافق على رسالة السماح اللي هتظهر.\n"
                + "4. على الكمبيوتر افتح Terminal أو CMD واكتب:\n\n"
                + command + "\n\n"
                + "بعدها التغيير المباشر هيشتغل على طول، والصلاحية بتفضل حتى بعد Restart.",
                "From a computer, one time only:\n\n"
                + "1. Enable Developer options: Settings, About phone, tap Build number seven times.\n"
                + "2. In Developer options, enable USB debugging.\n"
                + "3. Connect the phone by cable and accept the allow prompt.\n"
                + "4. On the computer, open Terminal or CMD and run:\n\n"
                + command + "\n\n"
                + "Direct switching then works instantly, and the grant survives reboot.");
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(shizuku ? t("شرح Shizuku", "Shizuku help")
                        : t("شرح ADB", "ADB help"))
                .setMessage(body)
                .setPositiveButton(t("نسخ الأمر", "Copy command"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                android.content.ClipboardManager cm =
                                        (android.content.ClipboardManager)
                                                getSystemService(CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(android.content.ClipData
                                            .newPlainText("TapSwitch", command));
                                }
                                Toast.makeText(SettingsActivity.this,
                                        t("الأمر اتنسخ", "Command copied"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton(t("إغلاق", "Close"), null)
                .show();
    }

    /** Row that asks Android to add the TapSwitch tile to Quick Settings. */
    private View tileCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        card.addView(Ui.iconBox(this, R.drawable.ic_nfc,
                Color.rgb(226, 236, 250), 48, 28, Ui.BLUE));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        titles.addView(Ui.text(this,
                t("أيقونة في مركز التحكم", "Icon in the control center"),
                16, true, Ui.INK));
        TextView sub = Ui.text(this,
                t("زي الواي فاي والبلوتوث. الضغطة عليها تبدّل للكارت اللي بعده على طول، أو تفتح الاختيار، حسب اختيارك تحت.",
                  "Like Wi-Fi and Bluetooth. Tapping cycles to the next card, or opens selection, as chosen below."),
                13, false, Ui.MUTED);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        titles.addView(sub);
        card.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView addBtn = Ui.text(this, t("إضافة", "Add"), 15, true, Color.WHITE);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setIncludeFontPadding(false);
        addBtn.setBackground(Ui.rounded(this, Ui.BLUE, 14, 0, 0));
        addBtn.setPadding(Ui.dp(this, 18), Ui.dp(this, 12), Ui.dp(this, 18), Ui.dp(this, 12));
        card.addView(addBtn);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestTile(); }
        });
        return card;
    }

    /** Row that opens system Accessibility settings to assign the shortcut. */
    private View accessibilityCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        card.addView(Ui.iconBox(this, R.drawable.ic_nfc,
                Color.rgb(226, 236, 250), 48, 28, Ui.BLUE));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        titles.addView(Ui.text(this,
                t("زرار عائم لاختيار الكارت", "Floating button for card selection"),
                16, true, Ui.INK));
        TextView sub = Ui.text(this,
                t("فعّل TapSwitch واختصاره من إعدادات إمكانية الوصول، والضغطة على الزرار العائم تفتح اختيار الكارت.",
                  "Enable TapSwitch and its shortcut in Accessibility settings; tapping the floating button opens card selection."),
                13, false, Ui.MUTED);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        titles.addView(sub);
        card.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView openBtn = Ui.text(this, t("فتح", "Open"), 15, true, Color.WHITE);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setIncludeFontPadding(false);
        openBtn.setBackground(Ui.rounded(this, Ui.BLUE, 14, 0, 0));
        openBtn.setPadding(Ui.dp(this, 18), Ui.dp(this, 12), Ui.dp(this, 18), Ui.dp(this, 12));
        card.addView(openBtn);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new android.content.Intent(
                            android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));
                } catch (Exception ex) {
                    Toast.makeText(SettingsActivity.this,
                            t("مش قادر أفتح إعدادات إمكانية الوصول",
                              "Could not open Accessibility settings"),
                            Toast.LENGTH_LONG).show();
                }
            }
        });
        return card;
    }


    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !Features.notificationsAllowed(this)) {
            requestPermissions(new String[]{
                    android.Manifest.permission.POST_NOTIFICATIONS}, 77);
        }
    }

    /** Generic settings toggle card in the direct-switch style. */
    private View toggleCard(String title, String subtitle, boolean checked,
                            final CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        card.addView(Ui.iconBox(this, R.drawable.ic_info,
                Color.rgb(226, 236, 250), 48, 28, Ui.BLUE));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        titles.addView(Ui.text(this, title, 16, true, Ui.INK));
        TextView sub = Ui.text(this, subtitle, 13, false, Ui.MUTED);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        titles.addView(sub);
        card.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Ui.BLUE, Color.rgb(203, 213, 225)}));
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        toggle.setOnCheckedChangeListener(listener);
        card.addView(toggle);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                toggle.setChecked(!toggle.isChecked());
            }
        });
        return card;
    }

    private View segmented(String[] labels, int selectedIndex,
                           final java.util.function.IntConsumer onPick) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setBackground(Ui.rounded(this, Color.WHITE, 16, Ui.BORDER, 1));
        wrap.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            boolean selected = i == selectedIndex;
            TextView segment = Ui.text(this,
                    (selected ? "✓ " : "") + labels[i],
                    14, selected, selected ? Color.WHITE : Ui.INK);
            segment.setGravity(Gravity.CENTER);
            if (selected) segment.setBackground(Ui.rounded(this, Ui.BLUE, 13, 0, 0));
            segment.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            segment.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onPick.accept(index); }
            });
            wrap.addView(segment, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return wrap;
    }

    private View tileActionSegmented() {
        String[] labels = {t("تبديل مباشر", "Cycle cards"),
                t("فتح البرنامج", "Open app")};
        return segmented(labels, Features.tileCycle(this) ? 0 : 1,
                new java.util.function.IntConsumer() {
                    @Override public void accept(int index) {
                        Features.setTileCycle(SettingsActivity.this, index == 0);
                        build();
                    }
                });
    }

    private View revertDurationSegmented() {
        final int[] values = {0, 1, 5, 15, 30};
        String[] labels = {t("إيقاف", "Off"), "1 " + t("د", "min"),
                "5 " + t("د", "min"), "15 " + t("د", "min"), "30 " + t("د", "min")};
        int current = Features.revertMinutes(this);
        int selected = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) selected = i;
        }
        return segmented(labels, selected, new java.util.function.IntConsumer() {
            @Override public void accept(int index) {
                Features.setRevertMinutes(SettingsActivity.this, values[index]);
                Features.rearmAutoRevert(SettingsActivity.this);
                build();
            }
        });
    }

    /** Radio list of visible cards to pick the primary (auto-revert target). */
    private View primaryPicker(PaymentServices.Result result) {
        java.util.List<PaymentServices.Entry> visible =
                PaymentServices.visiblePayment(this, result);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackground(Ui.rounded(this, Color.WHITE, 18, Ui.BORDER, 1));
        container.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
        if (visible.isEmpty()) {
            TextView empty = Ui.text(this,
                    t("مفيش كروت ظاهرة تختار منها الأساسي.",
                      "No visible cards to pick a primary from."),
                    14, false, Ui.MUTED);
            empty.setPadding(Ui.dp(this, 12), Ui.dp(this, 12),
                    Ui.dp(this, 12), Ui.dp(this, 12));
            container.addView(empty);
            return container;
        }
        String primary = Features.primaryKey(this);
        boolean first = true;
        for (final PaymentServices.Entry e : visible) {
            if (!first) container.addView(Ui.divider(this));
            first = false;
            boolean selected = e.key().equals(primary);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 12),
                    Ui.dp(this, 10), Ui.dp(this, 12));
            if (selected) row.setBackground(Ui.rounded(this, Ui.GREEN_BG, 14, 0, 0));
            row.addView(Ui.appIcon(this, e, 52));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 10), 0);
            texts.addView(Ui.text(this, PaymentServices.displayName(this, e),
                    17, true, Ui.INK));
            texts.addView(Ui.text(this,
                    selected ? t("الكارت الأساسي", "Primary card") : e.appLabel,
                    13, false, Ui.MUTED));
            row.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(Ui.radioDot(this, selected));
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Features.setPrimaryKey(SettingsActivity.this, e.key());
                    Features.rearmAutoRevert(SettingsActivity.this);
                    build();
                }
            });
            container.addView(row);
        }
        return container;
    }


    private TextView actionButton(String label, View.OnClickListener listener) {
        TextView btn = Ui.text(this, label, 15, true, Ui.BLUE);
        btn.setGravity(Gravity.CENTER);
        btn.setIncludeFontPadding(false);
        btn.setBackground(Ui.rounded(this, Color.rgb(226, 236, 250), 14, 0, 0));
        btn.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        btn.setOnClickListener(listener);
        return btn;
    }

    private void historyDialog() {
        java.util.List<String> lines = Features.historyLines(this);
        if (lines.isEmpty()) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle(t("سجل التبديلات", "Switch history"))
                    .setMessage(t("لسه مفيش تبديلات متسجلة.",
                            "No switches recorded yet."))
                    .setPositiveButton(t("تمام", "OK"), null)
                    .show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat(
                "dd/MM HH:mm", java.util.Locale.getDefault());
        for (String line : lines) {
            String[] parts = line.split("\t");
            if (parts.length < 3) continue;
            long when;
            try { when = Long.parseLong(parts[0]); } catch (Exception ex) { continue; }
            if (sb.length() > 0) sb.append("\n");
            sb.append(fmt.format(new java.util.Date(when)))
                    .append("  ·  ").append(parts[1])
                    .append("  (").append(Features.sourceLabel(this, parts[2]))
                    .append(")");
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(t("سجل التبديلات", "Switch history"))
                .setMessage(sb.toString())
                .setPositiveButton(t("تمام", "OK"), null)
                .setNegativeButton(t("مسح السجل", "Clear history"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                Features.clearHistory(SettingsActivity.this);
                                Toast.makeText(SettingsActivity.this,
                                        t("السجل اتمسح", "History cleared"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .show();
    }

    private static final int REQ_EXPORT = 201;
    private static final int REQ_IMPORT = 202;

    private void exportBackup() {
        android.content.Intent intent = new android.content.Intent(
                android.content.Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(android.content.Intent.EXTRA_TITLE,
                "tapswitch-backup.json");
        try {
            startActivityForResult(intent, REQ_EXPORT);
        } catch (Exception ex) {
            Toast.makeText(this, t("مش قادر أفتح اختيار الملف",
                    "Could not open the file picker"), Toast.LENGTH_LONG).show();
        }
    }

    private void importBackup() {
        android.content.Intent intent = new android.content.Intent(
                android.content.Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Exception ex) {
            Toast.makeText(this, t("مش قادر أفتح اختيار الملف",
                    "Could not open the file picker"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        android.net.Uri uri = data.getData();
        try {
            if (requestCode == REQ_EXPORT) {
                java.io.OutputStream out = getContentResolver().openOutputStream(uri);
                out.write(Backup.exportJson(this).getBytes("UTF-8"));
                out.close();
                Toast.makeText(this, t("الإعدادات اتصدّرت", "Settings exported"),
                        Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQ_IMPORT) {
                java.io.InputStream in = getContentResolver().openInputStream(uri);
                java.io.ByteArrayOutputStream buffer =
                        new java.io.ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int read;
                while ((read = in.read(chunk)) > 0) buffer.write(chunk, 0, read);
                in.close();
                Backup.importJson(this, buffer.toString("UTF-8"));
                Toast.makeText(this, t("الإعدادات اتستوردت", "Settings imported"),
                        Toast.LENGTH_SHORT).show();
                build();
            }
        } catch (Exception ex) {
            Toast.makeText(this, t("الملف ده مش نسخة TapSwitch سليمة",
                    "That file is not a valid TapSwitch backup"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void automationHelp() {
        final String action = AutomationReceiver.ACTION_SWITCH;
        String body = t(
                "في Tasker: Action ← System ← Send Intent.\n\n"
                + "Action: " + action + "\n"
                + "Target: Broadcast Receiver\n\n"
                + "واختار واحد من دول في الـ Extras:\n"
                + "card:CIB   (اسم الكارت زي ما هو ظاهر، أو اسم تطبيق البنك، أو الباكدج)\n"
                + "next:true   (الكارت اللي بعده)\n\n"
                + "لازم التبديل المباشر يكون شغال (روت أو صلاحية ممنوحة)، والأتمتة مفعّلة من هنا. أي برنامج يقدر يبعت الأمر ده، فسيبها مقفولة لو مش بتستخدمها.",
                "In Tasker: Action -> System -> Send Intent.\n\n"
                + "Action: " + action + "\n"
                + "Target: Broadcast Receiver\n\n"
                + "Add one of these Extras:\n"
                + "card:CIB   (card name as shown, bank app label, or package)\n"
                + "next:true   (next card)\n\n"
                + "Direct switching must work (root or granted permission) and automation must be enabled here. Any app can send this command, so leave it off if you do not use it.");
        new android.app.AlertDialog.Builder(this)
                .setTitle(t("إعداد Tasker", "Tasker setup"))
                .setMessage(body)
                .setPositiveButton(t("نسخ الـ Action", "Copy action"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                android.content.ClipboardManager cm =
                                        (android.content.ClipboardManager)
                                                getSystemService(CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(android.content.ClipData
                                            .newPlainText("TapSwitch", action));
                                }
                                Toast.makeText(SettingsActivity.this,
                                        t("اتنسخ", "Copied"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton(t("تمام", "OK"), null)
                .show();
    }

    private void requestTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            StatusBarManager sbm = (StatusBarManager) getSystemService(STATUS_BAR_SERVICE);
            if (sbm != null) {
                sbm.requestAddTileService(
                        new ComponentName(this, TapTileService.class),
                        "TapSwitch",
                        Icon.createWithResource(this, R.drawable.ic_tile),
                        new java.util.concurrent.Executor() {
                            @Override public void execute(Runnable r) { r.run(); }
                        },
                        new java.util.function.Consumer<Integer>() {
                            @Override public void accept(Integer result) {
                                runOnUiThread(new Runnable() {
                                    @Override public void run() {
                                        Toast.makeText(SettingsActivity.this,
                                                t("اسحب مركز التحكم من فوق هتلاقي أيقونة TapSwitch",
                                                  "Pull down the control center to find the TapSwitch icon"),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        });
                return;
            }
        }
        Toast.makeText(this,
                t("اسحب مركز التحكم من فوق، دوس تعديل، وضيف أيقونة TapSwitch",
                  "Pull down the control center, tap Edit, and add the TapSwitch icon"),
                Toast.LENGTH_LONG).show();
    }

    private void addSpace(LinearLayout parent, int dpValue) {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, dpValue)));
        parent.addView(space);
    }
}
