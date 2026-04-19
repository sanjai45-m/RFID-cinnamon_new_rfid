package com.UHF.scanlable.Pages.scan;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.MainActivity;
import com.UHF.scanlable.Pages.result.ActivityResultRFID;
import com.UHF.scanlable.Pages.Tag;
import com.UHF.scanlable.R;
import com.UHF.scanlable.Reader;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.MyRequest;
import com.UHF.scanlable.api.MyResponse;
import com.UHF.scanlable.api.auth.RetrofitClient;
import com.UHF.scanlable.utils.RFIDManager;
import com.UHF.scanlable.utils.helper.ToastManager;
import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;
import com.rfid.InventoryTagMap;
import com.rfid.trans.ReadTag;
import com.rfid.trans.ReaderParameter;
import com.rfid.trans.TagCallback;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FragmentRR extends Fragment {
    private static final String ARG_ROOM_NUMBER = "room_number";
    private static final String ARG_ASSET_COUNT = "asset_count";
    private static final String ARG_AREA_NAME = "area_name";
    private static final String FRAGMENT_TAG = "FragmentRR";

    private TextView circleAvatar;
    private String roomNumber;
    private boolean isRoomMode = false;
    private TextView totalTagContent;
    private TextView uniqueTagContent;
    private TextView readRateContent;
    private TextView readTimeContent;
    private FloatingActionButton inventoryButton;
    private LottieAnimationView lottieScanning;
    private boolean isScanning = false;
    private Timer timer;
    private int timeElapsed = 0;
    private final Map<String, Integer> dtIndexMap = new LinkedHashMap<>();
    private final List<InventoryTagMap> scannedTags = new CopyOnWriteArrayList<>();
    private final Map<String, Long> rateMap = new Hashtable<>();
    private ReaderParameter readerParameter;

    private static final int MSG_UPDATE_STATS = 0;
    private static final int SCAN_INTERVAL = 1000;
    private static final String TAG = "FragmentRR";
    private FloatingActionButton settingsButton;
    private static final int SETTINGS_REQUEST_CODE = 1001;

    private Handler mainHandler;
    private ApiService apiService;
    private String areaName;
    private int totalAssetCount;
    private View progressBar;
    private TextView progressText;
    private TextView scanStatusText;
    private ImageView progressRing;
    private ImageView progressRingBackground;
    private CardView assetCountCard;
    private ValueAnimator progressAnimator;
    private ObjectAnimator pulseAnimator;
    private ObjectAnimator rotationAnimator;
    private boolean isFirstScan = true;
    // Prevent multiple API calls


    private ImageView waveLayer1;
    private ImageView waveLayer2;
    private ImageView waveLayer3;
    private ObjectAnimator waveAnimator1;
    private ObjectAnimator waveAnimator2;
    private ObjectAnimator waveAnimator3;
    private AnimatorSet waveAnimatorSet;

    private boolean isApiCallInProgress = false;

    private final TagCallback rfidCallback = new TagCallback() {
        @Override
        public void tagCallback(ReadTag tag) {
            if (tag == null || !isScanning || !isAdded()) return;

            try {
                String epc = tag.epcId.toUpperCase();

                int encodingFormat = getActivity() != null ?
                        android.preference.PreferenceManager.getDefaultSharedPreferences(getActivity())
                                .getInt("selectedFormat", readerParameter != null ? readerParameter.AsciiPtr : 0) : 0;
                boolean useAscii = (encodingFormat == 1 && (readerParameter == null || readerParameter.TidLen == 0));

                if (useAscii) {
                    epc = hexToAscii(epc);
                }

                synchronized (dtIndexMap) {
                    Integer existingIndex = dtIndexMap.get(epc);
                    if (existingIndex == null) {
                        dtIndexMap.put(epc, dtIndexMap.size());
                        InventoryTagMap m = new InventoryTagMap();
                        m.strEPC = epc;
                        m.antenna = tag.antId;
                        m.strRSSI = String.valueOf(tag.rssi);
                        m.nReadCount = 1;
                        scannedTags.add(m);
                    } else {
                        InventoryTagMap old = scannedTags.get(existingIndex);
                        InventoryTagMap updated = new InventoryTagMap();
                        updated.strEPC = old.strEPC;
                        updated.antenna = old.antenna | tag.antId;
                        updated.strRSSI = String.valueOf(tag.rssi);
                        updated.nReadCount = old.nReadCount + 1;
                        scannedTags.set(existingIndex, updated);
                    }
                }

                mainHandler.removeMessages(MSG_UPDATE_STATS);
                mainHandler.sendEmptyMessage(MSG_UPDATE_STATS);
            } catch (Exception e) {
                Log.e(TAG, "Callback error", e);
            }
        }

        @Override public int CRCErrorCallBack(int reason) { return 0; }
        @Override public void FinishCallBack() {}
        @Override public int tagCallbackFailed(int reason) { return 0; }
    };

    public static FragmentRR newInstance(int assetCount, String areaName) {
        FragmentRR fragment = new FragmentRR();
        Bundle args = new Bundle();
        args.putInt(ARG_ASSET_COUNT, assetCount);
        args.putString(ARG_AREA_NAME, areaName);
        fragment.setArguments(args);
        return fragment;
    }

    public static FragmentRR newInstanceForRoom(String roomNumber, int assetCount) {
        FragmentRR fragment = new FragmentRR();
        Bundle args = new Bundle();
        args.putString(ARG_ROOM_NUMBER, roomNumber);
        args.putInt(ARG_ASSET_COUNT, assetCount);
        args.putString(ARG_AREA_NAME, "Room Number:" + roomNumber); // ✅ Set title here
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            areaName = getArguments().getString(ARG_AREA_NAME, "RFID Scanner"); // fallback
        }
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rr, container, false);
        TextView scanTitle = view.findViewById(R.id.scanTitle);
        scanTitle.setText(areaName); // Now always correct
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        settingsButton = view.findViewById(R.id.settingsButton);

        totalTagContent = view.findViewById(R.id.totalTagContent);
        uniqueTagContent = view.findViewById(R.id.uniqueTagContent);
        readRateContent = view.findViewById(R.id.readRateContent);
        readTimeContent = view.findViewById(R.id.readTimeContent);
        inventoryButton = view.findViewById(R.id.rr_inventoryButton);
        View resetButton = view.findViewById(R.id.resetvalue);
        View postDataButton = view.findViewById(R.id.postdata);
        circleAvatar = view.findViewById(R.id.circleAvatar);
        progressBar = view.findViewById(R.id.progressBar);
        progressText = view.findViewById(R.id.progressText);
        scanStatusText = view.findViewById(R.id.scanStatusText);
        progressRing = view.findViewById(R.id.progressRing);
        progressRingBackground = view.findViewById(R.id.progressRingBackground);
        assetCountCard = view.findViewById(R.id.assetCountCard);
        lottieScanning = view.findViewById(R.id.lottieScanning);

        // Initialize wave layers
        waveLayer1 = view.findViewById(R.id.waveLayer1);
        waveLayer2 = view.findViewById(R.id.waveLayer2);
        waveLayer3 = view.findViewById(R.id.waveLayer3);
        apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);

        if (getArguments() != null) {
            roomNumber = getArguments().getString(ARG_ROOM_NUMBER);
            totalAssetCount = getArguments().getInt(ARG_ASSET_COUNT);
            areaName = getArguments().getString(ARG_AREA_NAME);
            isRoomMode = roomNumber != null && !roomNumber.isEmpty();

            circleAvatar.setText(String.valueOf(totalAssetCount));
            totalTagContent.setText("0");
        }
        settingsButton.setOnClickListener(v -> navigateToSettings());

        resetButton.setOnClickListener(v -> resetValues());
        inventoryButton.setOnClickListener(v -> toggleScanning());
        postDataButton.setOnClickListener(v -> checkTags());

        try {
            readerParameter = Reader.rrlib.GetInventoryParameter();
        } catch (Exception e) {
            Log.e(TAG, "Failed to get reader params", e);
        }

        mainHandler = new Handler(Looper.getMainLooper(), msg -> {
            if (msg.what == MSG_UPDATE_STATS) {
                updateUI();
                return true;
            }
            return false;
        });

        view.setFocusableInTouchMode(true);
        view.requestFocus();
        view.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_F9 || keyCode == KeyEvent.KEYCODE_F10 ||
                        keyCode == KeyEvent.KEYCODE_F11 || keyCode == 305 || keyCode == 619 || keyCode == 621) {
                    toggleScanning();
                    return true;
                }
            }
            return false;
        });
        checkRfidStatus();

        // Check if we were scanning before and restore state
        checkAndRestoreScanState();
        setupAnimations();
    }
    private void setupAnimations() {
        // Setup progress bar initial state
        progressBar.getLayoutParams().width = 0;
        progressBar.requestLayout();

        // Create pulse animation for asset count card
        pulseAnimator = ObjectAnimator.ofFloat(assetCountCard, "scaleX", 1f, 1.1f, 1f);
        pulseAnimator.setDuration(1000);
        pulseAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ObjectAnimator.RESTART);

        // Create rotation animation for settings button
        rotationAnimator = ObjectAnimator.ofFloat(settingsButton, "rotation", 0f, 360f);
        rotationAnimator.setDuration(1000);
        rotationAnimator.setInterpolator(new LinearInterpolator());

        // Setup wave animations (Siri-style)
        setupWaveAnimations();
    }
    private void setupWaveAnimations() {
        // Wave 1 animation - scale and fade
        PropertyValuesHolder scaleX1 = PropertyValuesHolder.ofFloat("scaleX", 1f, 2f);
        PropertyValuesHolder scaleY1 = PropertyValuesHolder.ofFloat("scaleY", 1f, 2f);
        PropertyValuesHolder alpha1 = PropertyValuesHolder.ofFloat("alpha", 0.3f, 0f);

        waveAnimator1 = ObjectAnimator.ofPropertyValuesHolder(waveLayer1, scaleX1, scaleY1, alpha1);
        waveAnimator1.setDuration(2000);
        waveAnimator1.setRepeatCount(ObjectAnimator.INFINITE);
        waveAnimator1.setRepeatMode(ObjectAnimator.RESTART);

        // Wave 2 animation - delayed start
        PropertyValuesHolder scaleX2 = PropertyValuesHolder.ofFloat("scaleX", 1f, 2f);
        PropertyValuesHolder scaleY2 = PropertyValuesHolder.ofFloat("scaleY", 1f, 2f);
        PropertyValuesHolder alpha2 = PropertyValuesHolder.ofFloat("alpha", 0.2f, 0f);

        waveAnimator2 = ObjectAnimator.ofPropertyValuesHolder(waveLayer2, scaleX2, scaleY2, alpha2);
        waveAnimator2.setDuration(2000);
        waveAnimator2.setStartDelay(600);
        waveAnimator2.setRepeatCount(ObjectAnimator.INFINITE);
        waveAnimator2.setRepeatMode(ObjectAnimator.RESTART);

        // Wave 3 animation - further delayed
        PropertyValuesHolder scaleX3 = PropertyValuesHolder.ofFloat("scaleX", 1f, 2f);
        PropertyValuesHolder scaleY3 = PropertyValuesHolder.ofFloat("scaleY", 1f, 2f);
        PropertyValuesHolder alpha3 = PropertyValuesHolder.ofFloat("alpha", 0.1f, 0f);

        waveAnimator3 = ObjectAnimator.ofPropertyValuesHolder(waveLayer3, scaleX3, scaleY3, alpha3);
        waveAnimator3.setDuration(2000);
        waveAnimator3.setStartDelay(1200);
        waveAnimator3.setRepeatCount(ObjectAnimator.INFINITE);
        waveAnimator3.setRepeatMode(ObjectAnimator.RESTART);

        // Combine all wave animations
        waveAnimatorSet = new AnimatorSet();
        waveAnimatorSet.playTogether(waveAnimator1, waveAnimator2, waveAnimator3);
    }

    private void updateProgressBar(long totalReads) {
        if (totalAssetCount > 0) {
            int progress = (int) ((totalReads * 100) / totalAssetCount);
            progress = Math.min(progress, 100);

            progressText.setText(progress + "%");

            // Animate progress bar
            ViewGroup.LayoutParams params = progressBar.getLayoutParams();
            int targetWidth = (int) (progressBar.getParent() instanceof View ?
                    ((View) progressBar.getParent()).getWidth() * progress / 100 : 0);

            if (progressAnimator != null && progressAnimator.isRunning()) {
                progressAnimator.cancel();
            }

            progressAnimator = ValueAnimator.ofInt(params.width, targetWidth);
            progressAnimator.setDuration(300);
            progressAnimator.addUpdateListener(animation -> {
                params.width = (int) animation.getAnimatedValue();
                progressBar.setLayoutParams(params);
            });
            progressAnimator.start();
        }
    }
    private void checkRfidStatus() {
        if (scanStatusText == null) return;

        boolean isRfidInitialized = Reader.rrlib != null;

        if (!isRfidInitialized) {
            scanStatusText.setText("Note: RFID scanning works only on supported RFID-enabled devices.\nOn other devices, scan features will be disabled.");
            scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning_color));

            // Disable scan button if needed
            inventoryButton.setEnabled(false);
            inventoryButton.setAlpha(0.5f);
        } else {
            scanStatusText.setText("Ready to Scan");
            scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));

            // Enable scan button
            inventoryButton.setEnabled(true);
            inventoryButton.setAlpha(1f);
        }
    }
    private void updateScanStatus(long totalReads, int uniqueCount) {
        if (scanStatusText == null) return;

        // First check RFID status
        if (Reader.rrlib == null) {
            scanStatusText.setText("Note: RFID scanning works only on supported RFID-enabled devices.\nOn other devices, scan features will be disabled.");
            scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning_color));
            return;
        }

        // If RFID is initialized, show normal scanning status
        if (!isScanning) {
            scanStatusText.setText("Ready to Scan");
            scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        } else {
            if (totalReads == 0) {
                scanStatusText.setText("Scanning...");
                scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_color));
            } else {
                scanStatusText.setText("Found " + uniqueCount + " unique tags");
                scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.success_color));
            }
        }
    }

    private void animateNewTag() {
        // Scale animation for circle avatar
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(circleAvatar, "scaleX", 1f, 1.2f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(circleAvatar, "scaleY", 1f, 1.2f, 1f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY);
        animatorSet.setDuration(300);
        animatorSet.start();
    }

    private void navigateToSettings() {
        // Create an intent to open MainActivity with settings page selected
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.putExtra("SELECTED_TAB", 2); // 2 is the index for settings page
        startActivityForResult(intent, SETTINGS_REQUEST_CODE);
    }  @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SETTINGS_REQUEST_CODE) {
            // Settings were updated, apply them to current scanning
            applyCurrentSettings();
        }
    }    private void applyCurrentSettings() {
        try {
            if (Reader.rrlib == null) {
                ToastManager.makeText(getContext(), "RFID reader not initialized", Toast.LENGTH_SHORT).show();

                return;
            }

            // Get current settings from SharedPreferences
            SharedPreferences preferences = android.preference.PreferenceManager.getDefaultSharedPreferences(getActivity());

            int tidlen = preferences.getInt("tidlen", 0);
            int tidptr = preferences.getInt("tidptr", 0);
            int qvalue = preferences.getInt("qvalue", 4);
            int scanTime = preferences.getInt("ScanTime", 0);
            int session = preferences.getInt("session", 0);
            int jgTimes = preferences.getInt("jgTimes", 0);
            int encodingFormat = preferences.getInt("selectedFormat", 0);

            // Update reader parameters
            ReaderParameter param = Reader.rrlib.GetInventoryParameter();
            if (param != null) {
                param.QValue = qvalue;
                param.Session = session;
                param.TidLen = tidlen;
                param.TidPtr = tidptr;
                param.ScanTime = scanTime;

                // Handle session value
                int Session = session;
                if (Session == 4) Session = 255;
                param.Session = Session;
                param.Interval = jgTimes * 10;

                // Apply encoding format
                param.AsciiPtr = encodingFormat;

                Reader.rrlib.SetInventoryParameter(param);
                readerParameter = param; // Update local reference

                ToastManager.makeText(getContext(), "Settings applied", Toast.LENGTH_SHORT).show();

                // If currently scanning, restart with new settings
                if (isScanning) {
                    restartScanningWithNewSettings();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying settings", e);
            ToastManager.makeText(getContext(), "Error applying settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void restartScanningWithNewSettings() {
        if (isScanning) {
            // Stop current scanning
            RFIDManager.getInstance().stopScanning(FRAGMENT_TAG);
            isScanning = false;

            // Small delay to ensure clean stop
            new Handler().postDelayed(() -> {
                // Restart scanning with new settings
                startScanning();
            }, 100);
        }
    }

    private void checkAndRestoreScanState() {
        RFIDManager rfidManager = RFIDManager.getInstance();
        if (rfidManager.isScanning() && FRAGMENT_TAG.equals(rfidManager.getCurrentUser())) {
            // We were scanning before configuration change, restore state
            Log.d(TAG, "Restoring previous scan state");
            isScanning = true;
            inventoryButton.setImageResource(android.R.drawable.ic_media_pause);

            // Restart timer for UI updates
            startTimer();

            // Update UI immediately
            updateUI();
        }
    }

    private void startTimer() {
        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                timeElapsed++;
                mainHandler.removeMessages(MSG_UPDATE_STATS);
                mainHandler.sendEmptyMessage(MSG_UPDATE_STATS);
            }
        }, 0, SCAN_INTERVAL);
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void resetValues() {
        ToastManager.cancelCurrent();

        if (isScanning) {
            stopScanning();
        }
        synchronized (dtIndexMap) {
            scannedTags.clear();
            dtIndexMap.clear();
        }
        timeElapsed = 0;
        rateMap.clear();

        totalTagContent.setText("0");
        uniqueTagContent.setText("0");
        readRateContent.setText("0 (t/s)");
        readTimeContent.setText(secToTime(0));
        progressText.setText("0%");

        // Reset progress bar
        ViewGroup.LayoutParams params = progressBar.getLayoutParams();
        params.width = 0;
        progressBar.setLayoutParams(params);

        // Reset scan status
        scanStatusText.setText("Ready to Scan");
        scanStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));

        // Reset animations
        stopScanAnimations();
        ToastManager.makeText(getContext(), "Values Reset", Toast.LENGTH_SHORT).show();
    }

    private void toggleScanning() {
        if (isScanning) {
            stopScanning();
        } else {
            startScanning();
        }
    }
    private boolean isRfidConnected() {
        if (getActivity() == null) return false;
        SharedPreferences prefs = getActivity().getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE);
        return prefs.getBoolean("rfid_connected", false) && Reader.rrlib != null;
    }
    private void startScanning() {
        if (!isRfidConnected()) {
            ToastManager.makeText(getContext(), "RFID not connected. Please connect first.", Toast.LENGTH_SHORT).show();
            return;
        }

        RFIDManager rfidManager = RFIDManager.getInstance();
        if (rfidManager.isScanning()) {
            if (FRAGMENT_TAG.equals(rfidManager.getCurrentUser())) {
                return; // already ours
            } else {
                ToastManager.makeText(getContext(), "Scan active in another screen", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        try {
//            synchronized (dtIndexMap) { // Keep existing tags
//                scannedTags.clear(); // Do not clear if you want to resume
//                dtIndexMap.clear(); // Do not clear if you want to resume
//            }
//            timeElapsed = 0; // Do not reset if resuming
//            rateMap.clear(); // Do not clear if resuming

            boolean started = rfidManager.startScanning(rfidCallback, FRAGMENT_TAG);

            if (started) {
                isScanning = true;
                startTimer();
                inventoryButton.setImageResource(android.R.drawable.ic_media_pause);
                startScanAnimations();
                ToastManager.makeText(getContext(), "Scanning started", Toast.LENGTH_SHORT).show();
            } else {
               ToastManager.makeText(getContext(), "Wait for previous scan to finish", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Start error", e);
           ToastManager.makeText(getContext(), "Scan error", Toast.LENGTH_SHORT).show();
        }
    }
    private void startScanAnimations() {

        // Show and animate progress ring
        progressRing.setVisibility(View.VISIBLE);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(progressRing, "rotation", 0f, 360f);
        rotation.setDuration(2000);

        rotation.setRepeatCount(ObjectAnimator.INFINITE);
        rotation.setInterpolator(new LinearInterpolator());
        rotation.start();

        // Start pulse animation
        pulseAnimator.start();

        // Start wave animations (Siri-style)
        startWaveAnimations();
        lottieScanning.setVisibility(View.VISIBLE);
        lottieScanning.playAnimation();
        // Button scale animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(inventoryButton, "scaleX", 1f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(inventoryButton, "scaleY", 1f, 1.1f, 1f);
        AnimatorSet buttonAnim = new AnimatorSet();
        buttonAnim.playTogether(scaleX, scaleY);
        buttonAnim.setDuration(500);
        buttonAnim.start();
    }

    private void startWaveAnimations() {
        // Show wave layers
        waveLayer1.setVisibility(View.VISIBLE);
        waveLayer2.setVisibility(View.VISIBLE);
        waveLayer3.setVisibility(View.VISIBLE);

        // Reset wave layers to initial state
        waveLayer1.setScaleX(1f);
        waveLayer1.setScaleY(1f);
        waveLayer1.setAlpha(0.3f);

        waveLayer2.setScaleX(1f);
        waveLayer2.setScaleY(1f);
        waveLayer2.setAlpha(0.2f);

        waveLayer3.setScaleX(1f);
        waveLayer3.setScaleY(1f);
        waveLayer3.setAlpha(0.1f);

        // Start wave animations
        waveAnimatorSet.start();
    }
    private void stopScanning() {
        if (!isScanning) return;

        try {
            RFIDManager.getInstance().stopScanning(FRAGMENT_TAG);
            stopTimer();
            isScanning = false;
            inventoryButton.setImageResource(android.R.drawable.ic_media_play);
            stopScanAnimations();

           ToastManager.makeText(getContext(), "Scanning stopped", Toast.LENGTH_SHORT).show();

            List<String> scannedTagIds = getScannedTagIds();
            SharedPreferences prefs = getContext().getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE);
            String connectionMode = prefs.getString("connection_mode", "");
            if (scannedTagIds.isEmpty()) {
                if ("test200".equals(connectionMode)) {
                    // Test mode: add dummy to show something in UI
                    scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
                    Log.d(TAG, "Test mode active – added dummy tag for display");
                } else {
                    // Normal mode: notify user no tags found
                   ToastManager.makeText(getContext(), "No tags scanned", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "No tags scanned in normal mode");
                    return;
                }
            }


            if (isRoomMode) {
                // Call API with skip=true when stopping scan in room mode
                sendScannedTagsToServerRoomMode(true);
            } else {
                sendScannedTagsToServer();
            }

        } catch (Exception e) {
            Log.e(TAG, "Stop error", e);
        }
    }

    private void stopScanAnimations() {
        // Hide progress ring
        progressRing.setVisibility(View.INVISIBLE);
        progressRing.clearAnimation();
        lottieScanning.setVisibility(View.INVISIBLE);
        lottieScanning.cancelAnimation();
        // Stop pulse animation
        pulseAnimator.cancel();
        assetCountCard.setScaleX(1f);
        assetCountCard.setScaleY(1f);

        // Stop wave animations
        stopWaveAnimations();
    }

    private void stopWaveAnimations() {
        if (waveAnimatorSet != null && waveAnimatorSet.isRunning()) {
            waveAnimatorSet.cancel();
        }

        // Hide wave layers
        waveLayer1.setVisibility(View.INVISIBLE);
        waveLayer2.setVisibility(View.INVISIBLE);
        waveLayer3.setVisibility(View.INVISIBLE);

        // Reset wave layers
        waveLayer1.setScaleX(1f);
        waveLayer1.setScaleY(1f);
        waveLayer2.setScaleX(1f);
        waveLayer2.setScaleY(1f);
        waveLayer3.setScaleX(1f);
        waveLayer3.setScaleY(1f);
    }
    private void sendScannedTagsToServer() {
        if (areaName == null || areaName.isEmpty()) {
            return;
        }

        List<String> scannedTagIds = getScannedTagIds();
        SharedPreferences prefs = getContext().getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE);
        String connectionMode = prefs.getString("connection_mode", "");

        if (scannedTagIds.isEmpty()) {
            if ("test200".equals(connectionMode)) {
                // Test mode: add dummy to show something in UI
                scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
                Log.d(TAG, "Test mode active – added dummy tag for display");
            } else {
                // Normal mode: notify user no tags found
               ToastManager.makeText(getContext(), "No tags scanned", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "No tags scanned in normal mode");
                return;
            }
        }

        Log.d(TAG, "Sending " + scannedTagIds.size() + " tags to server for area: " + areaName);

        MyRequest request = new MyRequest(scannedTagIds);
        apiService.postval(areaName, true, request).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    MyResponse apiResponse = response.body();
                    processApiResponse(apiResponse, scannedTagIds.size());
                } else {
                    Log.e(TAG, "API call failed: " + response.code());
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                if (isAdded()) {
                    Log.e(TAG, "API call failed: " + t.getMessage());
                   ToastManager.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private List<String> getScannedTagIds() {
        List<String> tagIds;
        synchronized (dtIndexMap) {
            tagIds = new ArrayList<>(dtIndexMap.keySet());
        }
        return tagIds;
    }

    private void processApiResponse(MyResponse response, int totalScanned) {
        if (response == null || response.getResponses() == null) {
           ToastManager.makeText(getContext(), "Invalid response from server", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Tag> serverTags = response.getResponses();
        int found = 0, notFound = 0, invalid = 0;

        for (Tag tag : serverTags) {
            String status = tag.getStatus();
            if ("found".equalsIgnoreCase(status)) {
                found++;
            } else if ("not found".equalsIgnoreCase(status)) {
                notFound++;
            } else {
                invalid++;
            }
        }

         @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
                totalScanned, found, notFound, invalid);
       ToastManager.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("SetTextI18n")
    private void updateUI() {
        if (!isAdded()) return;

        int uniqueCount;
        long totalReads = 0;

        synchronized (dtIndexMap) {
            uniqueCount = dtIndexMap.size();
            for (InventoryTagMap tag : scannedTags) {
                totalReads += tag.nReadCount;
            }
        }

        circleAvatar.setText(String.valueOf(totalAssetCount));
        totalTagContent.setText(String.valueOf(totalReads));
        uniqueTagContent.setText(String.valueOf(uniqueCount));
        readTimeContent.setText(secToTime(timeElapsed));

        // Update progress bar based on total reads
        updateProgressBar(totalReads);

        // Update scan status
        updateScanStatus(totalReads, uniqueCount);

        Long before = rateMap.get("before");
        rateMap.put("before", totalReads);
        if (before != null && timeElapsed > 0) {
            readRateContent.setText((totalReads - before) + " (t/s)");
        } else {
            readRateContent.setText("0 (t/s)");
        }

        // Animate circle avatar when tags are found
        if (totalReads > 0 && isScanning) {
            animateNewTag();
        }
    }

    private String secToTime(long seconds) {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
        return formatter.format(seconds * 1000);
    }

    private static String hexToAscii(String hexStr) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < hexStr.length(); i += 2) {
            String str = hexStr.substring(i, Math.min(i + 2, hexStr.length()));
            output.append((char) Integer.parseInt(str, 16));
        }
        return output.toString();
    }

    private void checkTags() {
        if (isScanning) {
            stopScanning();
           ToastManager.makeText(getContext(), "Scan stopped, checking tags...", Toast.LENGTH_SHORT).show();
        }

        List<String> scannedTagIds = getScannedTagIds();
        SharedPreferences prefs = getContext().getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE);
        String connectionMode = prefs.getString("connection_mode", "");

        if (scannedTagIds.isEmpty()) {
            if ("test200".equals(connectionMode)) {
                // Test mode: add dummy to show something in UI
                scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
                Log.d(TAG, "Test mode active – added dummy tag for display");
            } else {
                // Normal mode: notify user no tags found
               ToastManager.makeText(getContext(), "No tags scanned", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "No tags scanned in normal mode");
                return;
            }
        }

        if (isRoomMode) {
            // Call API with skip=false when manually checking tags in room mode
            callTagValidationApiRoomMode(scannedTagIds, false);
        } else {
            callTagValidationApiForCheckTags(scannedTagIds);
        }
    }
    private void callTagValidationApiRoomMode(List<String> scannedTagIds, boolean skip) {
        if (isApiCallInProgress) return;
        isApiCallInProgress = true;

        MyRequest request = new MyRequest(scannedTagIds);
        Call<MyResponse> call = apiService.postStrings(roomNumber, skip, request);

        call.enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                isApiCallInProgress = false;
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "API call successful: " + call.request().url());
                    Log.e(TAG, "API Response Successful");
                    MyResponse apiResponse = response.body();
                    String jsonResponse = new Gson().toJson(apiResponse);
                    Log.d(TAG, "API Response Data: " + jsonResponse);

                    List<Tag> serverTags = apiResponse.getResponses();
                    if (serverTags == null || serverTags.isEmpty()) {
                       ToastManager.makeText(getContext(), "Empty response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int found = 0, notFound = 0, invalid = 0;
                    for (Tag tag : serverTags) {
                        String status = tag.getStatus();
                        if ("found".equalsIgnoreCase(status)) {
                            found++;
                        } else if ("not found".equalsIgnoreCase(status)) {
                            notFound++;
                        } else {
                            invalid++;
                        }
                    }

                           @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
                            scannedTagIds.size(), found, notFound, invalid);
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), message, Toast.LENGTH_LONG).show();

                        Integer reportId = serverTags.get(0).getUniqueReportKey();
                        if (reportId == null) reportId = 0;

                        Intent intent = new Intent(getContext(), ActivityResultRFID.class);
                        intent.putParcelableArrayListExtra("tags", new ArrayList<>(serverTags));
                        intent.putExtra("total", found + notFound + invalid);
                        intent.putExtra("found", found);
                        intent.putExtra("notFound", notFound);
                        intent.putExtra("invalid", invalid);
                        intent.putExtra("uniqueReportId", reportId);
                        startActivity(intent);
                    }
                } else {
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "API Call Failure: " + t.getMessage(), t);
                isApiCallInProgress = false;
                if (isAdded()) {
                   ToastManager.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    private void sendScannedTagsToServerRoomMode(boolean skip) {
        if (roomNumber == null || roomNumber.isEmpty()) {
            return;
        }

        List<String> scannedTagIds = getScannedTagIds();
        SharedPreferences prefs = getContext().getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE);
        String connectionMode = prefs.getString("connection_mode", "");

        if (scannedTagIds.isEmpty()) {
            if ("test200".equals(connectionMode)) {
                // Test mode: add dummy to show something in UI
                scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
                Log.d(TAG, "Test mode active – added dummy tag for display");
            } else {
                // Normal mode: notify user no tags found
               ToastManager.makeText(getContext(), "No tags scanned", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "No tags scanned in normal mode");
                return;
            }
        }

        Log.d(TAG, "Sending " + scannedTagIds.size() + " tags to server for room: " + roomNumber + " with skip=" + skip);

        MyRequest request = new MyRequest(scannedTagIds);
        apiService.postStrings(roomNumber, skip, request).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                // Log request data
                String requestJson = new Gson().toJson(request);
                Log.d(TAG, "Request Sent to " + call.request().url() + " with body: " + requestJson);

                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    MyResponse apiResponse = response.body();
                    String jsonResponse = new Gson().toJson(apiResponse);
                    Log.e(TAG, "API Response Data: " + jsonResponse);

                    processApiResponse(apiResponse, scannedTagIds.size());
                } else {
                    Log.e(TAG, "API call failed: " + response.code());
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                if (isAdded()) {
                    Log.e(TAG, "API call failed: " + t.getMessage());
                   ToastManager.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    private void callTagValidationApiForCheckTags(List<String> scannedTagIds) {
        if (isApiCallInProgress) return;
        isApiCallInProgress = true;

        MyRequest request = new MyRequest(scannedTagIds);
        Call<MyResponse> call;

        if (isRoomMode) {
            call = apiService.postStrings(roomNumber, false, request);
        } else {
            if (areaName == null || areaName.isEmpty()) {
                isApiCallInProgress = false;
                return;
            }
            call = apiService.postval(areaName, false, request);
        }

        call.enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                isApiCallInProgress = false;
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "API Response Successful");
                    // Log the request body
                    String requestJson = new Gson().toJson(request);
                    Log.d(TAG, "API Request Body: " + requestJson);

                    Log.d(TAG, "API call successful: " + call.request().url());

                    MyResponse apiResponse = response.body();
                    String jsonResponse = new Gson().toJson(apiResponse);
                    Log.d(TAG, "API Response Data: " + jsonResponse);

                    List<Tag> serverTags = apiResponse.getResponses();
                    if (serverTags == null || serverTags.isEmpty()) {
                        ToastManager.makeText(getContext(), "Empty response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int found = 0, notFound = 0, invalid = 0;
                    for (Tag tag : serverTags) {
                        String status = tag.getStatus();
                        if ("found".equalsIgnoreCase(status)) {
                            found++;
                        } else if ("not found".equalsIgnoreCase(status)) {
                            notFound++;
                        } else {
                            invalid++;
                        }
                    }

//                    @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
//                            scannedTagIds.size(), found, notFound, invalid);
                    if (isAdded()) {
//                        ToastManager.makeText(getContext(), message, Toast.LENGTH_LONG).show();

                        Integer reportId = serverTags.get(0).getUniqueReportKey();
                        if (reportId == null) reportId = 0;

                        Intent intent = new Intent(getContext(), ActivityResultRFID.class);
                        intent.putParcelableArrayListExtra("tags", new ArrayList<>(serverTags));
                        intent.putExtra("total", found + notFound + invalid);
                        intent.putExtra("found", found);
                        intent.putExtra("notFound", notFound);
                        intent.putExtra("invalid", invalid);
                        intent.putExtra("uniqueReportId", reportId);
                        startActivity(intent);
                    }
                } else {
                    if (isAdded()) {
                        ToastManager.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "API Call Failure: " + t.getMessage(), t);
                isApiCallInProgress = false;
                if (isAdded()) {
                    ToastManager.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void callTagValidationApi(List<String> scannedTagIds) {
        if (isApiCallInProgress) return;
        isApiCallInProgress = true;

        MyRequest request = new MyRequest(scannedTagIds);
        Call<MyResponse> call;

        if (isRoomMode) {
            call = apiService.postStrings(roomNumber, false, request);
        } else {
            if (areaName == null || areaName.isEmpty()) {
                isApiCallInProgress = false;
                return;
            }
            call = apiService.postval(areaName, false, request);
        }

        call.enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                isApiCallInProgress = false;
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "API Response Successful");
                    // Log the request body
                    String requestJson = new Gson().toJson(request);
                    Log.d(TAG, "API Request Body: " + requestJson);

                    Log.d(TAG, "API call successful: " + call.request().url());

                    MyResponse apiResponse = response.body();
                    String jsonResponse = new Gson().toJson(apiResponse);
                    Log.d(TAG, "API Response Data: " + jsonResponse);

                    List<Tag> serverTags = apiResponse.getResponses();
                    if (serverTags == null || serverTags.isEmpty()) {
                       ToastManager.makeText(getContext(), "Empty response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int found = 0, notFound = 0, invalid = 0;
                    for (Tag tag : serverTags) {
                        String status = tag.getStatus();
                        if ("found".equalsIgnoreCase(status)) {
                            found++;
                        } else if ("not found".equalsIgnoreCase(status)) {
                            notFound++;
                        } else {
                            invalid++;
                        }
                    }

                   @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
                            scannedTagIds.size(), found, notFound, invalid);
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), message, Toast.LENGTH_LONG).show();

                        Integer reportId = serverTags.get(0).getUniqueReportKey();
                        if (reportId == null) reportId = 0;

                        Intent intent = new Intent(getContext(), ActivityResultRFID.class);
                        intent.putParcelableArrayListExtra("tags", new ArrayList<>(serverTags));
                        intent.putExtra("total", found + notFound + invalid);
                        intent.putExtra("found", found);
                        intent.putExtra("notFound", notFound);
                        intent.putExtra("invalid", invalid);
                        intent.putExtra("uniqueReportId", reportId);
                        startActivity(intent);
                    }
                } else {
                    if (isAdded()) {
                       ToastManager.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "API Call Failure: " + t.getMessage(), t);
                isApiCallInProgress = false;
                if (isAdded()) {
                   ToastManager.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        Log.d(TAG, "onResume: Fragment resumed");
        // Check if we need to restore scan state when coming back from other fragments
        checkAndRestoreScanState();
    }

    @Override
    public void onPause() {
        super.onPause();
        ToastManager.cancelCurrent();

        Log.d(TAG, "onPause: Fragment paused");
        // Don't stop scanning automatically - let user control it
        // Only update UI state
        if (isScanning) {
            inventoryButton.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            inventoryButton.setImageResource(android.R.drawable.ic_media_play);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ToastManager.cancelCurrent(); // Important: clean up when fragment is destroyed

        Log.d(TAG, "onDestroyView: Fragment view destroyed");
        // Only stop if this fragment was the one scanning
        if (isScanning) {
            stopScanning();
        }
        stopTimer();
        mainHandler.removeCallbacksAndMessages(null);
    }
}