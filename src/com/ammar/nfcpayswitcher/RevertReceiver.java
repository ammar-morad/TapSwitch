package com.ammar.nfcpayswitcher;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/** Alarm fired: switch back to the primary card, or notify if that fails. */
public class RevertReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(final Context context, Intent intent) {
        final String primary = Features.primaryKey(context);
        if (primary == null) return;
        final ComponentName target = ComponentName.unflattenFromString(primary);
        if (target == null || PaymentServices.isDefault(context, target)) {
            Features.cancelAutoRevert(context);
            return;
        }
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = Lang.directSwitch(context)
                        && PaymentServices.tryDirectSwitch(context, target);
                if (ok) {
                    Features.onSwitched(context, target, "auto-revert");
                } else {
                    String name = target.getPackageName();
                    PaymentServices.Result result = PaymentServices.find(context);
                    for (PaymentServices.Entry e : result.payment) {
                        if (e.key().equals(primary)) {
                            name = PaymentServices.displayName(context, e);
                            break;
                        }
                    }
                    Features.notifyRevertFailed(context, name);
                }
                pending.finish();
            }
        }).start();
    }
}
