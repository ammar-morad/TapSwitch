package com.ammar.nfcpayswitcher;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import java.util.List;
import android.os.Handler;
import android.os.Looper;
import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** Quick Settings tile: shows the current default card; tap cycles to the next
 *  visible card directly (or opens card selection, per Settings). */
public class TapTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(Tile.STATE_ACTIVE);
        String current = currentDefaultName();
        tile.setLabel(current.length() > 0 ? current : "TapSwitch");
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle("TapSwitch");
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
                            Features.onSwitched(TapTileService.this, next.component, "tile");
                            String name = PaymentServices.displayName(
                                    TapTileService.this, next);
                            onStartListening();
                            vibrate();
                            Intent feedback = new Intent(TapTileService.this,
                                    FeedbackActivity.class);
                            feedback.putExtra(FeedbackActivity.EXTRA_NAME, name);
                            feedback.putExtra(FeedbackActivity.EXTRA_COLOR,
                                    Features.cardColor(TapTileService.this,
                                            next.key()));
                            feedback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            open(feedback);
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

    private void vibrate() {
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) {
                v.vibrate(VibrationEffect.createOneShot(60,
                        VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) {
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
