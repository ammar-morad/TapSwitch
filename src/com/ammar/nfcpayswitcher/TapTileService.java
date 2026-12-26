package com.ammar.nfcpayswitcher;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import java.util.List;

/** Quick Settings tile: shows the current default card, tap opens card selection. */
public class TapTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(Tile.STATE_ACTIVE);
        tile.setLabel("TapSwitch");
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(currentDefaultName());
        }
        tile.updateTile();
    }

    private String currentDefaultName() {
        try {
            PaymentServices.Result result = PaymentServices.find(this);
            List<PaymentServices.Entry> visible =
                    PaymentServices.visiblePayment(this, result);
            for (PaymentServices.Entry e : visible) {
                if (e.isDefault) return PaymentServices.displayName(this, e);
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public void onClick() {
        super.onClick();
        final Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (isLocked()) {
            unlockAndRun(new Runnable() {
                @Override public void run() { open(intent); }
            });
        } else {
            open(intent);
        }
    }

    private void open(Intent intent) {
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            startActivityAndCollapse(pi);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
