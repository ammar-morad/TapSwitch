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
    private ScrollView scroll;

    private String t(String ar, String en) {
        return Lang.t(this, ar, en);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        scroll.addView(root);
        setContentView(scroll);
        build();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        handleBackupResult(requestCode, resultCode, data);
    }

    // Single-open accordion: Cards open by default; opening a section
    // closes the previously open one, tapping the open one closes it.
    private int openIndex = 0;
    private final java.util.List<LinearLayout> sectionCards =
            new java.util.ArrayList<>();
    private final java.util.List<LinearLayout> sectionContents =
            new java.util.ArrayList<>();
    private final java.util.List<android.widget.FrameLayout> chevronBadges =
            new java.util.ArrayList<>();
    private final java.util.List<ImageView> chevronIcons =
            new java.util.ArrayList<>();

    /** One page, accordion sections: short when closed, everything
     *  expands in place, nothing hides behind navigation. */
    private void build() {
        final int keepScroll = scroll == null ? 0 : scroll.getScrollY();
        Ui.applyDirection(this, root);
        root.removeAllViews();
        sectionCards.clear();
        sectionContents.clear();
        chevronBadges.clear();
        chevronIcons.clear();
        root.addView(buildHeader());
        LinearLayout sheet = Ui.sheet(this, Ui.BG);
        sheet.setLayoutTransition(new android.animation.LayoutTransition());
        root.addView(sheet);

        // Pinned language card: always visible under the header, above
        // every accordion section, so anyone can find and change the
        // language even if they do not understand the current one.
        sheet.addView(languageCard());

        buildCards(section(sheet, 0, R.drawable.ic_card,
                t("الكروت", "Cards"),
                t("الظهور، الأساسي، الرجوع التلقائي، التغيير المباشر",
                  "Visibility, primary, auto-revert, direct switch"), null));
        buildLock(section(sheet, 1, R.drawable.ic_gear,
                t("القفل", "App lock"),
                t("قفل البصمة أو الباسورد عند الفتح",
                  "Fingerprint or password lock on open"), null));
        buildShortcuts(section(sheet, 2, R.drawable.ic_grid,
                t("الاختصارات", "Shortcuts"),
                t("مركز التحكم، الزرار العائم، اللانشر",
                  "Control center, floating button, launcher"), null));
        buildNotifications(section(sheet, 3, R.drawable.ic_bell,
                t("الإشعارات", "Notifications"),
                t("إشعار ثابت بالكارت الافتراضي",
                  "Ongoing default-card notification"), null));
        buildAutomation(section(sheet, 4, R.drawable.ic_bolt,
                t("الأتمتة", "Automation"),
                t("Tasker وأوامر التبديل الخارجية",
                  "Tasker and external switch commands"), null));
        buildBackupHistory(section(sheet, 5, R.drawable.ic_db,
                t("النسخ والسجل", "Backup & history"),
                t("تصدير واستيراد الإعدادات وسجل التبديلات",
                  "Export/import settings, switch history"), null));
        buildUpdates(section(sheet, 6, R.drawable.ic_globe,
                t("التحديثات", "Updates"),
                t("النسخة الحالية v2.8.1 وإشعارات النسخ الجديدة",
                  "Current version v2.8.1, new-version alerts"),
                updatesHeaderRow()));
        buildAbout(section(sheet, 7, R.drawable.ic_info,
                t("عن TapSwitch", "About TapSwitch"),
                t("البرنامج بيعمل إيه ولينك GitHub",
                  "What the app does, GitHub link"), null));

        // Plain footer below all sections, outside every card.
        TextView credit = Ui.text(this, "TapSwitch · By Ammar Morad · v2.8.1",
                12, false, Ui.MUTED);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 6));
        sheet.addView(credit);

        if (keepScroll > 0) {
            scroll.post(new Runnable() {
                @Override public void run() { scroll.scrollTo(0, keepScroll); }
            });
        }
    }

    /** Always visible under the Updates header, even when collapsed:
     *  current version + a Check now action. */
    private View updatesHeaderRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView version = Ui.pill(this, "v2.8.1",
                Color.rgb(220, 232, 250), Ui.BLUE_DEEP);
        row.addView(version);
        TextView check = Ui.text(this,
                t("التحقق دلوقتي", "Check now"), 14, true, Color.WHITE);
        check.setGravity(Gravity.CENTER);
        check.setIncludeFontPadding(false);
        check.setBackground(Ui.rounded(this, Ui.BLUE, 13, 0, 0));
        check.setPadding(Ui.dp(this, 16), Ui.dp(this, 10),
                Ui.dp(this, 16), Ui.dp(this, 10));
        check.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Updates.check(SettingsActivity.this, true);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(Ui.dp(this, 12));
        row.addView(check, lp);
        return row;
    }

    /** Accordion section card; returns its content column. The header
     *  (icon, title, contents subtitle, chevron badge) toggles in place.
     *  Single-open: opening one section closes the previous. */
    private LinearLayout section(LinearLayout sheet, final int index, int icon,
                                 String title, String subtitle, View headerExtra) {
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        android.animation.LayoutTransition lt =
                new android.animation.LayoutTransition();
        lt.setDuration(220);
        lt.enableTransitionType(android.animation.LayoutTransition.CHANGING);
        card.setLayoutTransition(lt);
        int padH = Ui.dp(this, 16);
        int padV = Ui.dp(this, 13);
        card.setPadding(padH, padV, padH, padV);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 10);
        card.setLayoutParams(lp);
        card.setElevation(Ui.dp(this, 1));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setMinimumHeight(Ui.dp(this, 52));
        head.addView(iconCircle(icon));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        texts.setPadding(Ui.dp(this, 13), 0, Ui.dp(this, 10), 0);
        TextView titleView = Ui.text(this, title, 17, true, Ui.BLUE_DEEP);
        titleView.setIncludeFontPadding(false);
        texts.addView(titleView);
        TextView sub = Ui.text(this, subtitle, 12, false, Ui.MUTED);
        sub.setIncludeFontPadding(false);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(sub);
        head.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Chevron in a soft circular badge; rotates 0 -> 180 when open.
        final android.widget.FrameLayout badge =
                new android.widget.FrameLayout(this);
        badge.setLayoutParams(new LinearLayout.LayoutParams(
                Ui.dp(this, 34), Ui.dp(this, 34)));
        final ImageView chevron = new ImageView(this);
        chevron.setImageResource(R.drawable.ic_chevron_down);
        badge.addView(chevron, new android.widget.FrameLayout.LayoutParams(
                Ui.dp(this, 19), Ui.dp(this, 19), Gravity.CENTER));
        head.addView(badge);
        card.addView(head);

        if (headerExtra != null) {
            addSpace(card, 12);
            card.addView(headerExtra);
        }

        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        View divider = new View(this);
        divider.setBackgroundColor(Ui.BORDER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Ui.dp(this, 1)));
        dlp.topMargin = Ui.dp(this, 13);
        dlp.bottomMargin = Ui.dp(this, 15);
        content.addView(divider, dlp);
        card.addView(content);

        sectionCards.add(card);
        sectionContents.add(content);
        chevronBadges.add(badge);
        chevronIcons.add(chevron);
        applySectionState(index, index == openIndex, false);

        head.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleSection(index); }
        });

        sheet.addView(card);
        return content;
    }

    private void toggleSection(int index) {
        if (index == openIndex) {
            openIndex = -1;
            applySectionState(index, false, true);
            return;
        }
        int previous = openIndex;
        openIndex = index;
        if (previous >= 0) applySectionState(previous, false, true);
        applySectionState(index, true, true);
        // Keep the newly opened header in view after the animation.
        final LinearLayout card = sectionCards.get(index);
        scroll.postDelayed(new Runnable() {
            @Override public void run() {
                int top = card.getTop()
                        + ((View) card.getParent()).getTop();
                int target = Math.max(0, top - Ui.dp(SettingsActivity.this, 12));
                if (target > scroll.getScrollY()) {
                    scroll.smoothScrollTo(0, target);
                }
            }
        }, 240);
    }

    private void applySectionState(int index, boolean isOpen, boolean animate) {
        LinearLayout card = sectionCards.get(index);
        LinearLayout content = sectionContents.get(index);
        android.widget.FrameLayout badge = chevronBadges.get(index);
        ImageView chevron = chevronIcons.get(index);
        content.setVisibility(isOpen ? View.VISIBLE : View.GONE);
        // Open section: subtle blue tint + stronger border; closed: white.
        card.setBackground(Ui.rounded(this,
                isOpen ? Color.rgb(246, 250, 255) : Color.WHITE, 20,
                isOpen ? Color.rgb(174, 203, 244) : Ui.BORDER, 1));
        android.graphics.drawable.GradientDrawable badgeBg =
                new android.graphics.drawable.GradientDrawable();
        badgeBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        badgeBg.setColor(isOpen ? Ui.BLUE : Color.rgb(231, 239, 250));
        badge.setBackground(badgeBg);
        chevron.setColorFilter(isOpen ? Color.WHITE : Ui.BLUE);
        float target = isOpen ? 180f : 0f;
        if (animate) {
            chevron.animate().rotation(target).setDuration(220)
                    .setInterpolator(
                            new android.view.animation.DecelerateInterpolator())
                    .start();
        } else {
            chevron.setRotation(target);
        }
    }

    private android.widget.FrameLayout iconCircle(int icon) {
        android.widget.FrameLayout circle = new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{Color.rgb(24, 116, 232), Color.rgb(8, 72, 190)});
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        circle.setBackground(bg);
        circle.setLayoutParams(new LinearLayout.LayoutParams(
                Ui.dp(this, 44), Ui.dp(this, 44)));
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setColorFilter(Color.WHITE);
        circle.addView(iv, new android.widget.FrameLayout.LayoutParams(
                Ui.dp(this, 24), Ui.dp(this, 24), Gravity.CENTER));
        return circle;
    }

    /** Always-visible language card, bilingual label, options each in
     *  their own language. Not part of the accordion. */
    private View languageCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.rounded(this, Color.WHITE, 20, Ui.BORDER, 1));
        card.setElevation(Ui.dp(this, 1));
        int padH = Ui.dp(this, 16);
        int padV = Ui.dp(this, 13);
        card.setPadding(padH, padV, padH, padV);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 10);
        card.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setMinimumHeight(Ui.dp(this, 52));
        head.addView(iconCircle(R.drawable.ic_globe));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        texts.setPadding(Ui.dp(this, 13), 0, Ui.dp(this, 10), 0);
        TextView title = Ui.text(this, "اللغة / Language", 17, true,
                Ui.BLUE_DEEP);
        title.setIncludeFontPadding(false);
        texts.addView(title);
        TextView sub = Ui.text(this,
                "اختر لغة البرنامج / Choose the app language",
                12, false, Ui.MUTED);
        sub.setIncludeFontPadding(false);
        sub.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(sub);
        head.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(head);
        addSpace(card, 12);
        card.addView(languageSegmented());
        return card;
    }

    private void buildLock(LinearLayout sheet) {
        // ---- Optional app lock ----
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_nfc,
                t("قفل البرنامج", "App Lock"),
                t("اختياري: لما البرنامج يفتح يطلب بصمة أو باسورد، أو يفتح على طول.",
                  "Optional: ask for fingerprint or password on open, or open directly."),
                -1, null));
        addSpace(sheet, 14);
        sheet.addView(lockSegmented());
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
            container.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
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
                "ضغطة طويلة على أي كارت: تسمية، لون، أو تحريك ترتيبه.",
                "Long-press a card: rename, color, or reorder it."),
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

        addSpace(sheet, 26);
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
        sheet.addView(infoBox(t(
                "مقفولة افتراضيًا لأن أي برنامج يقدر يبعت أمر التبديل. فعّلها بس لو هتستخدمها مع Tasker أو غيره.",
                "Off by default because any app can send the switch command. Enable only if you use it with Tasker or similar.")));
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
    }

    private void buildUpdates(LinearLayout sheet) {
        String latest = Updates.latestKnown(this);
        String versions = latest == null
                ? t("النسخة الحالية v2.8.1، ولسه ما اتحققش من أحدث نسخة.",
                    "Current version v2.8.1; latest version not checked yet.")
                : t("انت على v2.8.1 · الأحدث v" + latest + ".",
                    "You are on v2.8.1 · latest v" + latest + ".");
        sheet.addView(infoBox(versions + " " + t(
                "البرنامج بيستخدم النت لحاجة واحدة بس: التحقق من نسخة جديدة على GitHub. مبيبعتش أي بيانات عنك أو عن كروتك.",
                "The app uses the internet for one thing only: checking GitHub for a new version. It sends no data about you or your cards.")));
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
        sheet.addView(actionButton(
                t("التحقق من التحديثات دلوقتي", "Check for updates now"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Updates.check(SettingsActivity.this, true);
                    }
                }));
    }

    private void buildBackupHistory(LinearLayout sheet) {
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

        addSpace(sheet, 26);
        sheet.addView(Ui.sectionHeader(this, R.drawable.ic_layers,
                t("سجل التبديلات", "Switch history"),
                t("آخر تبديلاتك بالوقت، محفوظة على موبايلك بس.",
                  "Your latest switches with times, stored only on your phone."),
                -1, null));
        addSpace(sheet, 12);
        LinearLayout historyRow = new LinearLayout(this);
        historyRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView viewBtn = actionButton(t("عرض السجل", "View history"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { historyDialog(); }
                });
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hlp.setMarginEnd(Ui.dp(this, 10));
        historyRow.addView(viewBtn, hlp);
        historyRow.addView(actionButton(t("مسح السجل", "Clear history"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { clearHistoryConfirm(); }
                }), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(historyRow);
    }

    private void clearHistoryConfirm() {
        if (Features.historyLines(this).isEmpty()) {
            Toast.makeText(this, t("السجل فاضي أصلًا", "History is already empty"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(t("مسح السجل", "Clear history"))
                .setMessage(t("تمسح سجل التبديلات كله؟", "Clear the whole switch history?"))
                .setPositiveButton(t("مسح", "Clear"),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    android.content.DialogInterface d, int w) {
                                Features.clearHistory(SettingsActivity.this);
                                Toast.makeText(SettingsActivity.this,
                                        t("السجل اتمسح", "History cleared"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton(t("إلغاء", "Cancel"), null)
                .show();
    }

    private void buildAbout(LinearLayout sheet) {
        sheet.addView(actionButton(
                t("TapSwitch بيعمل إيه؟", "What does TapSwitch do?"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Features.showExplainer(SettingsActivity.this);
                    }
                }));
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
    }

    private View buildHeader() {
        HeaderView header = Ui.header(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = Ui.headerButton(this, Lang.isArabic(this) ? "→" : "←");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        row.addView(back);

        android.widget.ImageView appIcon = new android.widget.ImageView(this);
        appIcon.setImageResource(R.drawable.ic_app_icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                Ui.dp(this, 50), Ui.dp(this, 50));
        iconLp.setMarginStart(Ui.dp(this, 12));
        row.addView(appIcon, iconLp);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        TextView brand = Ui.text(this, "TapSwitch", 24, true, Color.WHITE);
        brand.setSingleLine(true);
        titles.addView(brand);
        TextView sub = Ui.text(this, t("مدير دفع NFC", "NFC Payment Manager"),
                13, false, Color.rgb(205, 225, 250));
        sub.setSingleLine(true);
        titles.addView(sub);
        row.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(headerMotif());
        header.addView(row);

        TextView big = Ui.text(this, t("الإعدادات", "Settings"), 30, true, Color.WHITE);
        big.setPadding(0, Ui.dp(this, 16), 0, 0);
        header.addView(big);
        return header;
    }

    /** Decorative phone/card motif drawn from shapes + the NFC icon,
     *  echoing the reference without copying its artwork. */
    private View headerMotif() {
        android.widget.FrameLayout motif = new android.widget.FrameLayout(this);
        motif.setLayoutParams(new LinearLayout.LayoutParams(
                Ui.dp(this, 88), Ui.dp(this, 74)));
        // Phone slab, tilted
        View phone = new View(this);
        android.graphics.drawable.GradientDrawable phoneBg =
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.rgb(10, 40, 110), Color.rgb(20, 90, 200)});
        phoneBg.setCornerRadius(Ui.dp(this, 12));
        phoneBg.setStroke(Ui.dp(this, 2), Color.argb(160, 140, 200, 255));
        phone.setBackground(phoneBg);
        phone.setRotation(14f);
        android.widget.FrameLayout.LayoutParams phoneLp =
                new android.widget.FrameLayout.LayoutParams(
                        Ui.dp(this, 46), Ui.dp(this, 76));
        phoneLp.leftMargin = Ui.dp(this, 6);
        motif.addView(phone, phoneLp);
        ImageView nfc = new ImageView(this);
        nfc.setImageResource(R.drawable.ic_nfc);
        nfc.setColorFilter(Color.rgb(150, 210, 255));
        nfc.setRotation(14f);
        android.widget.FrameLayout.LayoutParams nfcLp =
                new android.widget.FrameLayout.LayoutParams(
                        Ui.dp(this, 34), Ui.dp(this, 34));
        nfcLp.leftMargin = Ui.dp(this, 12);
        nfcLp.topMargin = Ui.dp(this, 14);
        motif.addView(nfc, nfcLp);
        // Card slab in front
        android.widget.FrameLayout cardSlab = new android.widget.FrameLayout(this);
        android.graphics.drawable.GradientDrawable cardBg =
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.rgb(40, 110, 240), Color.rgb(110, 60, 220)});
        cardBg.setCornerRadius(Ui.dp(this, 9));
        cardBg.setStroke(Ui.dp(this, 1), Color.argb(170, 190, 220, 255));
        cardSlab.setBackground(cardBg);
        cardSlab.setRotation(-8f);
        View chip = new View(this);
        chip.setBackground(Ui.rounded(this, Color.rgb(250, 205, 90), 3, 0, 0));
        android.widget.FrameLayout.LayoutParams chipLp =
                new android.widget.FrameLayout.LayoutParams(
                        Ui.dp(this, 15), Ui.dp(this, 11));
        chipLp.leftMargin = Ui.dp(this, 8);
        chipLp.topMargin = Ui.dp(this, 9);
        cardSlab.addView(chip, chipLp);
        ImageView cardNfc = new ImageView(this);
        cardNfc.setImageResource(R.drawable.ic_nfc);
        cardNfc.setColorFilter(Color.WHITE);
        android.widget.FrameLayout.LayoutParams cnLp =
                new android.widget.FrameLayout.LayoutParams(
                        Ui.dp(this, 18), Ui.dp(this, 18), Gravity.END);
        cnLp.topMargin = Ui.dp(this, 6);
        cnLp.rightMargin = Ui.dp(this, 6);
        cardSlab.addView(cardNfc, cnLp);
        android.widget.FrameLayout.LayoutParams cardLp =
                new android.widget.FrameLayout.LayoutParams(
                        Ui.dp(this, 62), Ui.dp(this, 40));
        cardLp.leftMargin = Ui.dp(this, 30);
        cardLp.topMargin = Ui.dp(this, 34);
        motif.addView(cardSlab, cardLp);
        return motif;
    }

    private View languageSegmented() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setBackground(Ui.rounded(this, Ui.BG, 16, Ui.BORDER, 1));
        wrap.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));

        final String[] values = {"auto", "ar", "en"};
        String[] labels = {"Auto", "عربي", "English"};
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
        wrap.setBackground(Ui.rounded(this, Ui.BG, 16, Ui.BORDER, 1));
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
                    cardMenu(e);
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
        card.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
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
        card.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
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
        card.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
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
        card.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
        int pad = Ui.dp(this, 16);
        card.setPadding(pad, pad, pad, pad);
        card.addView(Ui.iconBox(this, R.drawable.ic_info,
                Color.rgb(226, 236, 250), 48, 28, Ui.BLUE));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        titles.addView(Ui.text(this, title, 16, true, Ui.INK));
        TextView sub = Ui.text(this, subtitle, 12, false, Ui.MUTED);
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
        wrap.setBackground(Ui.rounded(this, Ui.BG, 16, Ui.BORDER, 1));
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
        container.setBackground(Ui.rounded(this, Ui.BG, 18, Ui.BORDER, 1));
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

    private void handleBackupResult(int requestCode, int resultCode,
                                    android.content.Intent data) {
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
                            Ui.renameDialog(SettingsActivity.this, e, new Runnable() {
                                @Override public void run() { build(); }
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
                        Features.setCardColor(SettingsActivity.this, e.key(),
                                which == 0 ? 0 : Features.PALETTE[which - 1]);
                        PaymentServices.updateWidgets(SettingsActivity.this);
                        Features.refreshOngoingNotification(SettingsActivity.this);
                        build();
                    }
                })
                .show();
    }

    private void moveCard(PaymentServices.Entry e, int delta) {
        PaymentServices.Result result = PaymentServices.find(this);
        java.util.List<PaymentServices.Entry> visible =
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
        build();
    }

    private void addSpace(LinearLayout parent, int dpValue) {
        View space = new View(this);
        space.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, dpValue)));
        parent.addView(space);
    }
}
