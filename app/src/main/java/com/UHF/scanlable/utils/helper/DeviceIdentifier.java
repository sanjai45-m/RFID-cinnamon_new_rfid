package com.UHF.scanlable.utils.helper;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

public class DeviceIdentifier {

    public static String getDeviceIdentifier(Context context) {
        String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        String model = Build.MODEL.replaceAll("[^a-zA-Z0-9]", ""); // Remove special chars
        return (androidId != null ? androidId.substring(0, Math.min(androidId.length(), 8)) : "unknown") + "_" + model;
    }}
