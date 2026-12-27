package com.ammar.nfcpayswitcher;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/** Ongoing-notification action: cycle to the next visible card. */
public class NextCardReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(final Context context, Intent intent) {
        final PaymentServices.Entry next = Features.nextCard(context);
        if (next == null) return;
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok = Lang.directSwitch(context)
                        && PaymentServices.tryDirectSwitch(context, next.component);
                if (ok) {
                    Features.onSwitched(context, next.component, "notification");
                    final String name = PaymentServices.displayName(context, next);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(
                            new Runnable() {
                                @Override public void run() {
                                    Toast.makeText(context, Lang.t(context,
                                            "بقى " + name + " هو الافتراضي",
                                            name + " is now the default"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    Intent open = new Intent(context, MainActivity.class);
                    open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    context.startActivity(open);
                }
                pending.finish();
            }
        }).start();
    }
}
