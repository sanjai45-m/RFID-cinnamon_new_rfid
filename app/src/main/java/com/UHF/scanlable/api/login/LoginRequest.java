
package com.UHF.scanlable.api.login;

import androidx.annotation.Nullable;

public class LoginRequest {
    private String UserIdentifier;
    private String Password;
    @Nullable
    private String DeviceId;
    @Nullable
    private String DeviceName;

    // Constructor with all fields (including device info)
    public LoginRequest(String userIdentifier, String password, @Nullable String deviceId, @Nullable String deviceName) {
        this.UserIdentifier = userIdentifier;
        this.Password = password;
        this.DeviceId = deviceId;
        this.DeviceName = deviceName;
    }

    // Optional: Keep old constructor for backward compatibility (if needed elsewhere)
    public LoginRequest(String userIdentifier, String password) {
        this(userIdentifier, password, null, null);
    }

    // Getters and Setters
    public String getUserIdentifier() {
        return UserIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        UserIdentifier = userIdentifier;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }

    @Nullable
    public String getDeviceId() {
        return DeviceId;
    }

    public void setDeviceId(@Nullable String deviceId) {
        DeviceId = deviceId;
    }

    @Nullable
    public String getDeviceName() {
        return DeviceName;
    }

    public void setDeviceName(@Nullable String deviceName) {
        DeviceName = deviceName;
    }
}