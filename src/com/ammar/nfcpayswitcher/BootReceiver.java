package com.ammar.nfcpayswitcher;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/** After reboot: restore the ongoing notification, shortcuts and revert alarm. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Features.refreshOngoingNotification(context);
        Features.refreshShortcuts(context);
        PaymentServices.updateWidgets(context);
        Features.rearmAutoRevert(context);
    }
}
