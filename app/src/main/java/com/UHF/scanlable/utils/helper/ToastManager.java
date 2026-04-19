package com.UHF.scanlable.utils.helper;

import android.content.Context;
import android.widget.Toast;

public class ToastManager {
    private static Toast currentToast;

    // Same method signature as default Toast
    public static Toast makeText(Context context, CharSequence text, int duration) {
        // Cancel previous toast if exists
        if (currentToast != null) {
            currentToast.cancel();
        }

        // Create new toast
        currentToast = Toast.makeText(context, text, duration);
        return currentToast;
    }

    // Overload for string resource
    public static Toast makeText(Context context, int resId, int duration) {
        return makeText(context, context.getString(resId), duration);
    }

    // Helper method to show immediately (optional)
    public static void showToast(Context context, String message) {
        makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void cancelCurrent() {
        if (currentToast != null) {
            currentToast.cancel();
            currentToast = null;
        }
    }
}