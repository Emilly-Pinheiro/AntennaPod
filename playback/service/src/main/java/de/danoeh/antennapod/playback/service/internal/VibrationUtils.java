package de.danoeh.antennapod.playback.service.internal;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public final class VibrationUtils {
    private static final int DEFAULT_AMPLITUDE_MARKER = -1;

    private VibrationUtils() {
    }

    public static void vibrate(Context context, long durationMs) {
        vibrate(context, durationMs, DEFAULT_AMPLITUDE_MARKER);
    }

    public static void vibrate(Context context, long durationMs, int amplitude) {
        Vibrator vibrator = getVibrator(context);
        if (vibrator == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int resolvedAmplitude = amplitude == DEFAULT_AMPLITUDE_MARKER
                    ? VibrationEffect.DEFAULT_AMPLITUDE : amplitude;
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, resolvedAmplitude));
        } else {
            vibrator.vibrate(durationMs);
        }
    }

    private static Vibrator getVibrator(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager)
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vibratorManager != null ? vibratorManager.getDefaultVibrator() : null;
        }
        return (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }
}
