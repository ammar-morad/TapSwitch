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

    private ComponentName target;
    private String name;
    private boolean launched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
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
            if (now) Features.onSwitched(this, target);
        }
        finish();
    }
}
