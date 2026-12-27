package com.ammar.nfcpayswitcher;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import java.util.List;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/** Quick Settings tile: shows the current default card; tap cycles to the next
 *  visible card directly (or opens card selection, per Settings). */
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
        final Runnable action = new Runnable() {
            @Override public void run() {
                if (Features.tileCycle(TapTileService.this) && cycleToNext()) {
                    return;
                }
                Intent intent = new Intent(TapTileService.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                open(intent);
            }
        };
        if (isLocked()) {
            unlockAndRun(action);
        } else {
            action.run();
        }
    }

    /** Direct cycle; returns false when it cannot switch silently. */
    private boolean cycleToNext() {
        if (!Lang.directSwitch(this)) return false;
        final PaymentServices.Entry next = Features.nextCard(this);
        if (next == null) return false;
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = PaymentServices.tryDirectSwitch(
                        TapTileService.this, next.component);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        if (ok) {
                            Features.onSwitched(TapTileService.this, next.component);
                            String name = PaymentServices.displayName(
                                    TapTileService.this, next);
                            Toast.makeText(TapTileService.this, Lang.t(
                                    TapTileService.this,
                                    "بقى " + name + " هو الافتراضي",
                                    name + " is now the default"),
                                    Toast.LENGTH_SHORT).show();
                            onStartListening();
                        } else {
                            Intent intent = new Intent(TapTileService.this,
                                    MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            open(intent);
                        }
                    }
                });
            }
        }).start();
        return true;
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
