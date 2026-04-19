package com.UHF.scanlable;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.bld.RFIDManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.UHF.scanlable.Pages.DeviceNewActivity;
import com.UHF.scanlable.utils.helper.ToastManager;
import com.lckj.lcrrgxmodule.factory.LcModule;
import com.rfid.PowerUtil;

import java.util.HashMap;

public class Connect232 extends AppCompatActivity {

    private static final String TAG = "CONNECT_RS232";
    private static String devport = "/dev/ttyS3";
    private static String devport2 = "/dev/ttyS2";

    private TextView mConectButton, txtSerialPort;
    private RadioButton mBaud57600View, mBaud115200View;
    private Context mContext;
    private RadioButton mTestModeView;

    // New UI components for VPN-style design
    private View outerRing, glowEffect;
    private TextView statusText, connectedIcon;
    private ProgressBar connectProgress;
    private CardView connectButtonContainer, statusCircle;
    private boolean isConnecting = false;
    private boolean isConnected = false;
    private Handler autoConnectHandler;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_connect232);

        autoConnectHandler = new Handler();
        initializeEnhancedViews();

        PowerUtil.power("1");
        mContext = this;

        boolean autoMode = false;
        try {
            RFIDManager rfidManager = RFIDManager.getDefaultInstance(mContext);
            Log.e(TAG, "getRFIDType --> " + rfidManager.getRFIDType());
            if (rfidManager.getRFIDType() == 0x10 || rfidManager.getRFIDType() == 0x20) {
                Reader.rrlib = new LcModule(this).createProduct();
                txtSerialPort.setText(devport);
                autoMode = true;
            } else {
                Toast.makeText(mContext, "Unsupported RFID type", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "RFID init failed", e);
        }

        // ALWAYS start animation on startup
        startConnectingAnimation();

        if (autoMode) {
            // Auto-connect once after 1 second
            autoConnectHandler.postDelayed(this::autoConnectPort, 1000);
        } else {
            // Manual mode: keep animation running, wait for user click
            setupManualConnection();
            // Do NOT connect automatically
        }
    }
    private void initializeEnhancedViews() {
        // Initialize basic views
        txtSerialPort = findViewById(R.id.txtSerialPort);
        mConectButton = findViewById(R.id.textview_connect);
        mBaud57600View = findViewById(R.id.baud_57600);
        mBaud115200View = findViewById(R.id.baud_115200);
        mTestModeView = findViewById(R.id.test_mode);

        // Initialize new VPN-style UI components
        outerRing = findViewById(R.id.outer_ring);
        statusText = findViewById(R.id.status_text);
        connectProgress = findViewById(R.id.connect_progress);
        connectedIcon = findViewById(R.id.connected_icon);
        glowEffect = findViewById(R.id.glow_effect);
        connectButtonContainer = findViewById(R.id.connect_button_container);
        statusCircle = findViewById(R.id.status_circle);

        // Set up click listeners for new UI
        connectButtonContainer.setOnClickListener(v -> handleConnectClick());
        autoConnectHandler = new Handler();

        // Set UHF2 as default (hidden radio button)
        mBaud115200View.setChecked(true);

        // Initialize in disconnected state
        showDisconnectedState();
    }

    private void handleConnectClick() {
        if (isConnecting) return;

        // Stop animation only when user clicks
        showDisconnectedState(); // This stops animation

        if (!isConnected) {
            startConnectingAnimation();
            autoConnectHandler.postDelayed(this::manualConnect, 1000);
        } else {
            disconnectDevice();
        }
    }

    private void startConnectingAnimation() {
        isConnecting = true;

        // Outer ring rotation
        outerRing.setVisibility(View.VISIBLE);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(outerRing, "rotation", 0f, 360f);
        rotation.setDuration(3000);
        rotation.setRepeatCount(ObjectAnimator.INFINITE);
        rotation.start();

        // Glow pulse
        glowEffect.setVisibility(View.VISIBLE);
        ObjectAnimator pulse = ObjectAnimator.ofFloat(glowEffect, "alpha", 0.3f, 0.8f, 0.3f);
        pulse.setDuration(1000);
        pulse.setRepeatCount(ObjectAnimator.INFINITE);
        pulse.start();

        // Button subtle pulse
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(connectButtonContainer, "scaleX", 1f, 1.05f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(connectButtonContainer, "scaleY", 1f, 1.05f);

        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleX.setRepeatMode(ObjectAnimator.REVERSE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatMode(ObjectAnimator.REVERSE);

        AnimatorSet buttonPulse = new AnimatorSet();
        buttonPulse.playTogether(scaleX, scaleY);
        buttonPulse.setDuration(800);
        buttonPulse.start();

        // UI updates
        connectProgress.setVisibility(View.VISIBLE);
        mConectButton.setVisibility(View.INVISIBLE);
        connectedIcon.setVisibility(View.INVISIBLE);
        statusText.setText("Connecting...");
        statusText.setTextColor(getResources().getColor(R.color.app_color));
    }    private void showConnectedState() {
        isConnecting = false;
        isConnected = true;
        outerRing.setVisibility(View.INVISIBLE);
        outerRing.clearAnimation();
        glowEffect.setVisibility(View.INVISIBLE);
        glowEffect.clearAnimation();

        // Update UI
        connectProgress.setVisibility(View.INVISIBLE);
        connectedIcon.setVisibility(View.VISIBLE);
        mConectButton.setText("Disconnect");
        mConectButton.setVisibility(View.VISIBLE);
        statusText.setText("Connected");
        statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        // Pulse animation for connected state
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(statusCircle, "scaleX", 1f, 1.05f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(statusCircle, "scaleY", 1f, 1.05f, 1f);
        AnimatorSet pulseSet = new AnimatorSet();
        pulseSet.playTogether(scaleX, scaleY);
        pulseSet.setDuration(500);
        pulseSet.start();
    }

    private void showDisconnectedState() {
        isConnecting = false;
        isConnected = false;

        // Stop animations
        outerRing.setVisibility(View.INVISIBLE);
        outerRing.clearAnimation();
        glowEffect.setVisibility(View.INVISIBLE);
        glowEffect.clearAnimation();

        // Update UI
        connectProgress.setVisibility(View.INVISIBLE);
        connectedIcon.setVisibility(View.INVISIBLE);
        mConectButton.setText("Connect");
        mConectButton.setVisibility(View.VISIBLE);
        statusText.setText("Ready to Connect");
        statusText.setTextColor(getResources().getColor(android.R.color.darker_gray));
    }
    private void keepConnectingAnimation(String message, int colorRes) {
        // Keep animation running!
        connectProgress.setVisibility(View.VISIBLE);
        mConectButton.setVisibility(View.INVISIBLE);
        connectedIcon.setVisibility(View.INVISIBLE);
        statusText.setText(message);
        statusText.setTextColor(getResources().getColor(colorRes));
        // DO NOT stop outerRing or glowEffect!
    }
    private void disconnectDevice() {
        try {
            if (Reader.rrlib != null) {
                Reader.rrlib.DisConnect();
            }

            // Optional: re-init if needed
            Reader.rrlib = new LcModule(this).createProduct();

            showDisconnectedState();
            Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show();

            // Retry once after disconnect
            startConnectingAnimation();
            autoConnectHandler.postDelayed(this::autoConnectPort, 1000);

            SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
            prefs.edit().putBoolean("isConnected", false).apply();

        } catch (Exception e) {
            Log.e(TAG, "Error disconnecting", e);
        }
    }

    private void autoConnectPort() {
        int res = -1;
        try {
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                res = Reader.rrlib.Connect(devport2, 115200);
                if (res == 48) res = Reader.rrlib.Connect(devport, 57600);
            } else {
                res = Reader.rrlib.Connect(devport, 115200);
                if (res == 48) res = Reader.rrlib.Connect(devport, 57600);
            }

            if (res == 0) {
                showConnectedState(); // Stops animation — OK
                Toast.makeText(this, "Connected!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(this::navigateToMainActivity, 1500);
                getSharedPreferences("RFID_PREFS", MODE_PRIVATE)
                        .edit().putBoolean("rfid_connected", true).apply();
            } else {
                // ❌ DO NOT stop animation!
                // Just update status text
                statusText.setText("Connection failed");
                statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                Log.e(TAG, "Auto-connect failed: " + res);
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in autoConnectPort", e);
            statusText.setText("Error");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }
    private void setupManualConnection() {
        try {
            Reader.rrlib = new LcModule(this).createProduct();
            txtSerialPort.setText(devport);

            mBaud57600View.setOnClickListener(v -> {
                try {
                    Reader.rrlib = new LcModule(Connect232.this).createProduct(0x20);
                    Toast.makeText(Connect232.this, "GX Mode Selected", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error setting GX mode", e);
                }
            });

            mBaud115200View.setOnClickListener(v -> {
                try {
                    Reader.rrlib = new LcModule(Connect232.this).createProduct(0x10);
                    Toast.makeText(Connect232.this, "RR Mode Selected", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error setting RR mode", e);
                }
            });

            mTestModeView.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                prefs.edit().putString("connection_mode", "test200").apply();

                ToastManager.makeText(Connect232.this, "Test Mode Activated", Toast.LENGTH_SHORT).show();
                navigateToMainActivity();
            });

        } catch (Throwable ex) {
            Log.e(TAG, "Error in manual connection setup", ex);
            Toast.makeText(Connect232.this, "Error initializing RFID module", Toast.LENGTH_LONG).show();
        }
    }

    private void manualConnect() {
        int result;
        try {
            if (Reader.rrlib == null) {
                Toast.makeText(this, "RFID module not initialized", Toast.LENGTH_SHORT).show();
                showDisconnectedState();
                return;
            }

            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                result = Reader.rrlib.Connect(devport2, 115200);
                if (result == 48) {
                    result = Reader.rrlib.Connect(devport, 57600);
                }
            } else {
                result = Reader.rrlib.Connect(devport, 115200);
                if (result == 48) {
                    result = Reader.rrlib.Connect(devport, 57600);
                }
            }

            if (result == 0) {
                showConnectedState();
                Toast.makeText(this, getString(R.string.openport_success), Toast.LENGTH_SHORT).show();

                SharedPreferences sharedPreferences = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                sharedPreferences.edit().putBoolean("isConnected", true).apply();

                new Handler().postDelayed(this::navigateToMainActivity, 1500);
            } else {
                showDisconnectedState();
                Toast.makeText(this, getString(R.string.openport_failed), Toast.LENGTH_SHORT).show();

                Log.e(TAG, "Manual connect failed: " + result);
                SharedPreferences sharedPreferences = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                sharedPreferences.edit().putBoolean("isConnected", false).apply();
            }
        } catch (Exception e) {
            showDisconnectedState();
            Log.e(TAG, "Manual connect exception", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(Connect232.this, DeviceNewActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showExitConfirmation();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Exit App")
                .setMessage("Are you sure you want to exit?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (autoConnectHandler != null) {
            autoConnectHandler.removeCallbacksAndMessages(null);
        }
        if (outerRing != null) outerRing.clearAnimation();
        if (glowEffect != null) glowEffect.clearAnimation();
    }

    static HashMap<Integer, Integer> soundMap = new HashMap<>();
    private static SoundPool soundPool;
    private static AudioManager am;
}