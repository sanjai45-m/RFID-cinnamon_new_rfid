package com.UHF.scanlable.api.logout;

import androidx.annotation.Nullable;

public class LogoutRequest {
    @Nullable
    private String DeviceId;
    @Nullable
    private String DeviceName;

    public LogoutRequest(@Nullable String deviceId, @Nullable String deviceName) {
        this.DeviceId = deviceId;
        this.DeviceName = deviceName;
    }

    // Getters (optional but good practice)
    @Nullable
    public String getDeviceId() {
        return DeviceId;
    }

    @Nullable
    public String getDeviceName() {
        return DeviceName;
    }
}