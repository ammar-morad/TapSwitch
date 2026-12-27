package com.ammar.nfcpayswitcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/** Transparent trampoline used by the widget: opens the system dialog, then closes. */
public class SwitchActivity extends Activity {

    public static final String EXTRA_PACKAGE = "pkg";
    public static final String EXTRA_CLASS = "cls";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_SOURCE = "source";
    public static final String EXTRA_CYCLE = "cycle";

    private ComponentName target;
    private String name;
    private String source = "widget";
    private boolean launched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String src = intent.getStringExtra(EXTRA_SOURCE);
        if (src != null) source = src;
        if (intent.getBooleanExtra(EXTRA_CYCLE, false)) {
            cycle();
            return;
        }
        String pkg = intent.getStringExtra(EXTRA_PACKAGE);
        String cls = intent.getStringExtra(EXTRA_CLASS);
        name = intent.getStringExtra(EXTRA_NAME);
        if (pkg == null || cls == null) {
            finish();
            return;
        }
        target = new ComponentName(pkg, cls);
        if (savedInstanceState != null && savedInstanceState.getBoolean("launched")) {
            finish();
            return;
        }
        if (PaymentServices.isDefault(this, target)) {
            Toast.makeText(this, Lang.t(this,
                    (name != null ? name : "ده") + " هو الافتراضي أصلًا",
                    (name != null ? name : "This") + " is already the default"),
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        launched = true;
        PaymentServices.requestSwitch(this, target);
    }

    /** Small-widget tap: cycle to next card, big confirmation like the tile. */
    private void cycle() {
        if (!Lang.directSwitch(this)) { openMain(); return; }
        final PaymentServices.Entry next = Features.nextCard(this);
        if (next == null) { openMain(); return; }
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = PaymentServices.tryDirectSwitch(
                        SwitchActivity.this, next.component);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (ok) {
                            Features.onSwitched(SwitchActivity.this,
                                    next.component, "widget");
                            Intent feedback = new Intent(SwitchActivity.this,
                                    FeedbackActivity.class);
                            feedback.putExtra(FeedbackActivity.EXTRA_NAME,
                                    PaymentServices.displayName(
                                            SwitchActivity.this, next));
                            feedback.putExtra(FeedbackActivity.EXTRA_COLOR,
                                    Features.cardColor(SwitchActivity.this,
                                            next.key()));
                            startActivity(feedback);
                        } else {
                            openMain();
                            return;
                        }
                        finish();
                    }
                });
            }
        }).start();
    }

    private void openMain() {
        Intent open = new Intent(this, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(open);
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("launched", launched);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PaymentServices.REQUEST_CHANGE_DEFAULT && target != null) {
            boolean now = PaymentServices.isDefault(this, target);
            Toast.makeText(this,
                    now ? Lang.t(this,
                            "بقى " + (name != null ? name : "") + " هو الدفع الافتراضي",
                            (name != null ? name : "It") + " is now the payment default")
                            : Lang.t(this, "الافتراضي ما اتغيرش", "The default did not change"),
                    Toast.LENGTH_SHORT).show();
            if (now) Features.onSwitched(this, target, source);
        }
        finish();
    }
}
