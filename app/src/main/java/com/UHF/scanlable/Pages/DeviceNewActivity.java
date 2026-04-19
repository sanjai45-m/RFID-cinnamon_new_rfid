    package com.UHF.scanlable.Pages;
    import android.content.BroadcastReceiver;
    import android.content.IntentFilter;
    import android.net.wifi.WifiManager;
    import android.net.wifi.WifiInfo;
    import android.os.BatteryManager;
    import android.telephony.TelephonyManager;

    import android.annotation.SuppressLint;
    import android.content.Context;
    import android.content.DialogInterface;
    import android.content.Intent;
    import android.content.SharedPreferences;
    import android.graphics.Color;
    import android.graphics.PorterDuff;
    import android.graphics.drawable.Drawable;
    import android.net.ConnectivityManager;
    import android.net.Network;
    import android.net.NetworkCapabilities;
    import android.net.NetworkInfo;
    import android.net.NetworkRequest;
    import android.os.Build;
    import android.os.Bundle;
    import android.telephony.TelephonyManager;
    import android.util.Log;
    import android.view.Menu;
    import android.view.MenuItem;
    import android.view.SubMenu;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.Button;
    import android.widget.ImageView;
    import android.widget.PopupWindow;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AlertDialog;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.appcompat.widget.Toolbar;
    import androidx.core.content.ContextCompat;
    import androidx.drawerlayout.widget.DrawerLayout;
    import androidx.fragment.app.Fragment;
    import androidx.fragment.app.FragmentTransaction;


    import com.UHF.scanlable.Allvalues;
    import com.UHF.scanlable.Pages.area.AreaFragment;
    import com.UHF.scanlable.MainActivity;
    import com.UHF.scanlable.Pages.reports.ScannedReportsActivity;
    import com.UHF.scanlable.R;
    import com.UHF.scanlable.Reader;
    import com.UHF.scanlable.api.ApiService;
    import com.UHF.scanlable.api.auth.RetrofitClient;
    import com.UHF.scanlable.api.logout.LogoutRequest;
    import com.UHF.scanlable.fragment.ReadFragment;
    import com.UHF.scanlable.utils.ProgressDialogUtil;
    import com.UHF.scanlable.utils.helper.DeviceIdentifier;
    import com.google.android.material.bottomnavigation.BottomNavigationView;
    import com.google.android.material.bottomsheet.BottomSheetDialog;
    import com.google.android.material.navigation.NavigationView;
    import com.UHF.scanlable.Login.LoginRfid;
    import com.google.gson.Gson;
    import com.lckj.lcrrgxmodule.factory.LcModule;

    import java.io.File;
    import java.io.IOException;

    import okhttp3.ResponseBody;
    import retrofit2.Call;
    import retrofit2.Callback;
    import retrofit2.Response;

    public class DeviceNewActivity extends AppCompatActivity {

        private static final String KEY_DISPLAY_NAME = "displayName";
        private static final String KEY_USERNAME = "username";
        private static final String USER_ROLE = "userRole";

        private DrawerLayout drawerLayout;
        private PopupWindow connectionStatusPopup;
        private NavigationView navigationView;
        private Toolbar toolbar;
        private TextView connectionStatusText;
        private ImageView connectionStatusDot;
        private ConnectivityManager.NetworkCallback networkCallback;
        private BottomNavigationView bottomNavigationView;
        private TextView toolbarTitle;
        private ImageView menuIcon , notificationIcon;
        private boolean isRfidConnected = false; // Add this field
        private Button connectButton; // Declare connectButton as a field
        private static final String SHARED_PREFS_NAME = "MyPrefs";

        private ImageView batteryIcon;
        private TextView batteryPercentage;
        private TextView batteryStatus;
        private BroadcastReceiver batteryReceiver;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_device_new);

            connectionStatusDot = findViewById(R.id.connection_status_dot);
            connectionStatusText = findViewById(R.id.connection_status_text); // 👈 Add this
            // Initial check
            updateConnectionStatus();

            // Listen for network changes
            setupNetworkCallback();
            initializeViews();
            // Setup popup window
            TextView popupView = new TextView(this);
            popupView.setPadding(32, 16, 32, 16);
            popupView.setTextColor(Color.WHITE);
            popupView.setTextSize(14);
            popupView.setElevation(8f);

// Create PopupWindow
            connectionStatusPopup = new PopupWindow(
                    popupView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true // focusable → dismiss on outside tap
            );

// Optional: Add shadow (if needed)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                connectionStatusPopup.setElevation(8f);
            }
            connectionStatusDot.setOnClickListener(v -> {
                // Load saved URL from SharedPreferences
                SharedPreferences prefs = getSharedPreferences("AppConfig", Context.MODE_PRIVATE);
                String savedUrl = prefs.getString("api_base_url", "domain.com"); // fallback to "domain.com"

                popupView.setText(savedUrl);
                popupView.setBackgroundColor(ContextCompat.getColor(DeviceNewActivity.this, R.color.green));
                connectionStatusPopup.showAsDropDown(connectionStatusDot, 10, 8);

                popupView.postDelayed(() -> {
                    if (connectionStatusPopup.isShowing()) {
                        connectionStatusPopup.dismiss();
                    }
                }, 3000);
            });// Set click listener on the dot
//            connectionStatusDot.setOnClickListener(v -> {
//                String statusText = "";
//                int bgColor = 0;
//
//                if (isNetworkAvailableAndValid()) {
//                    if (isWifiConnected()) {
//                        String networkName = getActiveNetworkName();
//                        statusText = "Connected to " + networkName;
//                    } else if (isMobileConnected()) {
//                        statusText = "Connected via " + getActiveNetworkName();
//                    } else {
//                        statusText = "Connected";
//                    }
//                    bgColor = ContextCompat.getColor(DeviceNewActivity.this, R.color.green);
//                } else if (isNetworkAvailableButNoInternet()) {
//                    statusText = "Weak Connection";
//                    bgColor = ContextCompat.getColor(DeviceNewActivity.this, R.color.yellow);
//                } else {
//                    statusText = "No Connection";
//                    bgColor = ContextCompat.getColor(DeviceNewActivity.this, R.color.red4);
//                }
//
//                popupView.setText(statusText);
//                popupView.setBackgroundColor(bgColor);
//                connectionStatusPopup.showAsDropDown(connectionStatusDot, 10, 8);
//
//                popupView.postDelayed(() -> {
//                    if (connectionStatusPopup.isShowing()) {
//                        connectionStatusPopup.dismiss();
//                    }
//                }, 3000);
//            });
            setupToolbar();
            setupNavigationDrawer();
            setupBottomNavigation();
            NavigationView navigationView = findViewById(R.id.nav_view);
            View footerView = getLayoutInflater().inflate(R.layout.drawer_footer, navigationView, false);
            navigationView.addView(footerView);
            batteryIcon = footerView.findViewById(R.id.battery_icon);
            batteryPercentage = footerView.findViewById(R.id.battery_percentage);
            batteryStatus = footerView.findViewById(R.id.battery_status);

            connectButton = footerView.findViewById(R.id.btn_connect);

            // Set initial battery status
            updateBatteryStatus();
            connectButton = footerView.findViewById(R.id.btn_connect); // Initialize the field

    // Set initial text based on stored state or default
            updateRfidConnectionButton();

            connectButton.setOnClickListener(v -> {
                if (isRfidConnected) {
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Disconnect")
                            .setMessage("Are you sure you want to disconnect from RFID?")
                            .setPositiveButton("Disconnect", (dialog, which) -> disconnectRfid())
                            .setNegativeButton("Cancel", null)
                            .show();

                } else {
                    connectRfid();
                }
            });
            checkInitialRfidConnection();
            // Load Area fragment by default
            loadFragment(new AreaFragment());
            toolbarTitle.setText("Area");

            // ✅ Delay selection to ensure it works
            bottomNavigationView.post(new Runnable() {
                @Override
                public void run() {
                    bottomNavigationView.setSelectedItemId(R.id.nav_area);
                }
            });
        }



        private void updateBatteryStatus() {
            BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
            int batteryLevel = -1;

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                batteryLevel = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            }

            // Fallback for older devices
            if (batteryLevel == -1) {
                Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (batteryIntent != null) {
                    int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                    if (level != -1 && scale != -1) {
                        batteryLevel = (int) ((level / (float) scale) * 100);
                    }
                }
            }

            // Get charging status
            IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryStatusIntent = registerReceiver(null, ifilter);
            int status = batteryStatusIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL;

            // Update UI
            int finalBatteryLevel = batteryLevel;
            runOnUiThread(() -> {
                if (finalBatteryLevel != -1) {
                    batteryPercentage.setText("Battery: " + finalBatteryLevel + "%");

                    // Update icon based on battery level and charging status
                    if (isCharging) {
                        batteryIcon.setImageResource(R.drawable.battery_charging);
                        batteryStatus.setText("Charging");
                        batteryStatus.setTextColor(ContextCompat.getColor(this, R.color.blue));
                        batteryStatus.setVisibility(View.VISIBLE);
                    } else {
                        batteryStatus.setVisibility(View.GONE);
                        if (finalBatteryLevel >= 80) {
                            batteryIcon.setImageResource(R.drawable.battery_full);
                        } else if (finalBatteryLevel >= 20) {
                            batteryIcon.setImageResource(R.drawable.battery_medium);
                        } else {
                            batteryIcon.setImageResource(R.drawable.battery_low);
                        }
                    }
                } else {
                    batteryPercentage.setText("Battery: Unknown");
                    batteryIcon.setImageResource(R.drawable.battery_full);
                }
            });
        }

        private void setupBatteryMonitoring() {
            batteryReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    updateBatteryStatus();
                }
            };

            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_BATTERY_CHANGED);
            filter.addAction(Intent.ACTION_POWER_CONNECTED);
            filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
            registerReceiver(batteryReceiver, filter);
        }

        @Override
        protected void onResume() {
            super.onResume();
            setupBatteryMonitoring();
            updateBatteryStatus(); // Update immediately when activity resumes
        }

        @Override
        protected void onPause() {
            super.onPause();
            if (batteryReceiver != null) {
                unregisterReceiver(batteryReceiver);
            }
        }

        private void updateConnectionStatusTextOnly() {
            boolean isConnected = isNetworkAvailableAndValid();
            boolean isNetworkAvailable = isNetworkAvailableButNoInternet();

            if (isConnected) {
                connectionStatusText.setText("Connected");
                connectionStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            } else if (isNetworkAvailable) {
                connectionStatusText.setText("Weak");
                connectionStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            } else {
                connectionStatusText.setText("No Connection");
                connectionStatusText.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            }
        }
        private void checkInitialRfidConnection() {
            SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
            boolean wasConnected = prefs.getBoolean("rfid_connected", false);

            if (wasConnected && Reader.rrlib != null) {
                isRfidConnected = true;
            } else {
                isRfidConnected = false;
                Reader.rrlib = null; // Reset if needed
            }
            updateRfidConnectionButton();
        }
        private void connectRfid() {
            try {
                // Initialize rrlib if not already done
                if (Reader.rrlib == null) {
                    Reader.rrlib = new LcModule(this).createProduct();
                }

                int res;
                String port = "/dev/ttyS3"; // Default
                int baud = 115200;

                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                    port = "/dev/ttyS2";
                    res = Reader.rrlib.Connect(port, baud);
                    if (res == 48) { // Port busy or wrong baud
                        port = "/dev/ttyS3";
                        baud = 57600;
                        res = Reader.rrlib.Connect(port, baud);
                    }
                } else {
                    res = Reader.rrlib.Connect(port, baud);
                    if (res == 48) {
                        baud = 57600;
                        res = Reader.rrlib.Connect(port, baud);
                    }
                }

                if (res == 0) {
                    isRfidConnected = true;
                    getSharedPreferences("RFID_PREFS", MODE_PRIVATE)
                            .edit()
                            .putBoolean("rfid_connected", true)
                            .apply();
                    Toast.makeText(this, "RFID Connected", Toast.LENGTH_SHORT).show();
                } else {
                    isRfidConnected = false;
                    getSharedPreferences("RFID_PREFS", MODE_PRIVATE)
                            .edit()
                            .putBoolean("rfid_connected", false)
                            .apply();
                    Toast.makeText(this, "RFID Connect Failed: " + res, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Log.e("RFID", "Connection error", e);
                isRfidConnected = false;
                Toast.makeText(this, "RFID Connection Error", Toast.LENGTH_SHORT).show();
            } finally {
                updateRfidConnectionButton(); // Refresh UI
            }
        }

        @SuppressLint("MissingPermission")
        private String getActiveNetworkName() {
            if (isWifiConnected()) {
                return getWifiName();
            } else if (isMobileConnected()) {
                // Don't risk crashing for minor UX detail
                return "Mobile Network";
            } else {
                return "Unknown";
            }
        }
        @SuppressLint("MissingPermission")
        private String getWifiName() {
            try {
                WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                if (wifiManager != null && wifiManager.isWifiEnabled()) {
                    WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                    if (wifiInfo != null) {
                        NetworkInfo.DetailedState state = WifiInfo.getDetailedStateOf(wifiInfo.getSupplicantState());
                        if (state == NetworkInfo.DetailedState.CONNECTED || state == NetworkInfo.DetailedState.OBTAINING_IPADDR) {
                            String wifiname = wifiInfo.getSSID();
                            if (wifiname != null && wifiname.startsWith("\"") && wifiname.endsWith("\"")) {
                                wifiname = wifiname.substring(1, wifiname.length() - 1);
                            }
                            if (wifiname != null && !wifiname.isEmpty() && !wifiname.equals("<unknown ssid>")) {
                                return wifiname;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.e("WifiName", "Error getting WiFi name", e);
            }
            return "Wi-Fi";
        }
        private boolean isWifiConnected() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkCapabilities capabilities = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            }
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        }

        private boolean isMobileConnected() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkCapabilities capabilities = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            }
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
        }

        @SuppressLint("MissingPermission")
        private String getMobileNetworkType() {
            TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            if (tm == null) return "Mobile";

            try {
                // This may throw SecurityException on Android 10+
                int networkType = tm.getNetworkType();
                switch (networkType) {
                    case TelephonyManager.NETWORK_TYPE_NR:
                        return "5G";
                    case TelephonyManager.NETWORK_TYPE_LTE:
                        return "4G";
                    case TelephonyManager.NETWORK_TYPE_HSPA:
                    case TelephonyManager.NETWORK_TYPE_HSDPA:
                    case TelephonyManager.NETWORK_TYPE_HSUPA:
                    case TelephonyManager.NETWORK_TYPE_EVDO_0:
                    case TelephonyManager.NETWORK_TYPE_EVDO_A:
                        return "3G";
                    case TelephonyManager.NETWORK_TYPE_GPRS:
                    case TelephonyManager.NETWORK_TYPE_EDGE:
                        return "2G";
                    default:
                        return "Mobile";
                }
            } catch (SecurityException e) {
                Log.w("DeviceNewActivity", "Access to getNetworkType() denied", e);
                // Fallback: just say "Mobile" without details
                return "Mobile";
            }
        }
        private void updateRfidConnectionButton() {
            if (isRfidConnected) {
                connectButton.setText("RFID \nConnected "); // Show "Connected" when actually connected
                connectButton.setBackgroundResource(R.drawable.rounded_button_connected); // ✅ Use drawable instead of color
            } else {
                connectButton.setText("Disconnected"); // Show "Disconnected" when not connected
                connectButton.setBackgroundResource(R.drawable.rounded_button_disconnected); // ✅ Use drawable instead of color
            }
        }
        private void disconnectRfid() {
            try {
                if (Reader.rrlib != null) {
                    Reader.rrlib.DisConnect(); // Fixed: Remove capital 'C' - should be Disconnect()
                    isRfidConnected = false;
                    getSharedPreferences("RFID_PREFS", MODE_PRIVATE)
                            .edit()
                            .putBoolean("rfid_connected", false)
                            .apply();
                    Toast.makeText(this, "RFID Disconnected", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {

                Log.e("RFID", "Disconnection error", e);
                Toast.makeText(this, "Disconnection Error", Toast.LENGTH_SHORT).show();
            } finally {
                updateRfidConnectionButton();
            }
        }
        private void setupNetworkCallback() {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager == null) return;

            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    updateConnectionStatus();
                }

                public void onLost(@NonNull Network network) {
                    updateConnectionStatus();
                }
            };

            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
            } else {
                connectivityManager.registerNetworkCallback(request, networkCallback);
            }
        }

        private void updateConnectionStatus() {
            boolean isConnected = isNetworkAvailableAndValid();
            boolean isNetworkAvailable = isNetworkAvailableButNoInternet();

            runOnUiThread(() -> {
                if (isConnected) {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_green);
                    connectionStatusText.setText("Connected");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                } else if (isNetworkAvailable) {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_yellow);
                    connectionStatusText.setText("Weak");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                } else {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_red);
                    connectionStatusText.setText("No Connection");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                }
            });
        }

        private boolean isNetworkAvailableAndValid() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkCapabilities capabilities = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            }
            if (capabilities == null) return false;

            boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            boolean hasValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

            return hasInternet && hasValidated;
        }

        private boolean isNetworkAvailableButNoInternet() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
            // But not validated → likely captive portal or no real internet
        }
        private void initializeViews() {
            drawerLayout = findViewById(R.id.drawer_layout);
            navigationView = findViewById(R.id.nav_view);
            toolbar = findViewById(R.id.toolbar);
            bottomNavigationView = findViewById(R.id.bottom_navigation);
            toolbarTitle = findViewById(R.id.toolbar_title);
            menuIcon = findViewById(R.id.menu_icon);
            notificationIcon = findViewById(R.id.notification_icon);
        }
        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (networkCallback != null) {
                ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    cm.unregisterNetworkCallback(networkCallback);
                }
            }
        }
        private void setupToolbar() {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayShowTitleEnabled(false);
            }

            // Menu button click listener
            menuIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (drawerLayout.isDrawerOpen(navigationView)) {
                        drawerLayout.closeDrawer(navigationView);
                    } else {
                        drawerLayout.openDrawer(navigationView);
                    }
                }
            });
            notificationIcon.setOnClickListener(v -> {
                // ✅ Allow opening MainActivity even if RFID is not connected
                Intent intent = new Intent(DeviceNewActivity.this, MainActivity.class);
                startActivity(intent);
            });
        }

        private void setupNavigationDrawer() {
            // Set up the header view if you want to access its elements
            View headerView = navigationView.getHeaderView(0);
            TextView userName = headerView.findViewById(R.id.user_name);
            TextView userEmail = headerView.findViewById(R.id.user_email);
            TextView userRoles = headerView.findViewById(R.id.user_role);

            // Set user data if available
            SharedPreferences prefs = getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);
            String displayName = prefs.getString(KEY_DISPLAY_NAME, "User");
            String userRole = prefs.getString(USER_ROLE, "Role");
            userName.setText(displayName);
            userRoles.setText(userRole);
            // Set individual icon colors programmatically
            setIndividualIconColors();

            navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    // Clear previous selections
                    Menu menu = navigationView.getMenu();
                    for (int i = 0; i < menu.size(); i++) {
                        MenuItem menuItem = menu.getItem(i);
                        if (menuItem.hasSubMenu()) {
                            SubMenu subMenu = menuItem.getSubMenu();
                            for (int j = 0; j < subMenu.size(); j++) {
                                subMenu.getItem(j).setChecked(false);
                            }
                        } else {
                            menuItem.setChecked(false);
                        }
                    }

                    // Set current item as checked
                    item.setChecked(true);

                    if (id == R.id.nav_profile) {
                        loadFragment(new AreaFragment());
                        toolbarTitle.setText("Area");
                        bottomNavigationView.setSelectedItemId(R.id.nav_area);
                    } else if (id == R.id.nav_about) {
                        clearAppCache();
                    } else if (id == R.id.nav_help) {
                        Intent intent = new Intent(DeviceNewActivity.this, AboutOur.class);
                        startActivity(intent);
                    } else if (id == R.id.settings) {
                        if (isRfidConnected && Reader.rrlib != null) {
                            Intent intent = new Intent(DeviceNewActivity.this, MainActivity.class);
                            startActivity(intent);
                        } else {
                            Toast.makeText(DeviceNewActivity.this, "RFID not connected", Toast.LENGTH_SHORT).show();
                        }
                    } else if (id == R.id.nav_logout) {
                        logoutUser();
                    }

                    drawerLayout.closeDrawer(navigationView);
                    return true;
                }
            });
        }

        private void setIndividualIconColors() {
            Menu menu = navigationView.getMenu();

            // Home - Red
            MenuItem homeItem = menu.findItem(R.id.nav_profile);
            if (homeItem != null) {
                Drawable homeIcon = homeItem.getIcon();
                if (homeIcon != null) {
                    homeIcon.setColorFilter(ContextCompat.getColor(this, R.color.home_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Clear Cache - Teal
            MenuItem clearCacheItem = menu.findItem(R.id.nav_about);
            if (clearCacheItem != null) {
                Drawable clearCacheIcon = clearCacheItem.getIcon();
                if (clearCacheIcon != null) {
                    clearCacheIcon.setColorFilter(ContextCompat.getColor(this, R.color.clear_cache_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Settings - Blue
            MenuItem settingsItem = menu.findItem(R.id.settings);
            if (settingsItem != null) {
                Drawable settingsIcon = settingsItem.getIcon();
                if (settingsIcon != null) {
                    settingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.settings_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Help - Light Salmon
            MenuItem helpItem = menu.findItem(R.id.nav_help);
            if (helpItem != null) {
                Drawable helpIcon = helpItem.getIcon();
                if (helpIcon != null) {
                    helpIcon.setColorFilter(ContextCompat.getColor(this, R.color.help_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Logout - Bright Red
            MenuItem logoutItem = menu.findItem(R.id.nav_logout);
            if (logoutItem != null) {
                Drawable logoutIcon = logoutItem.getIcon();
                if (logoutIcon != null) {
                    logoutIcon.setColorFilter(ContextCompat.getColor(this, R.color.logout_color), PorterDuff.Mode.SRC_IN);
                }
            }
        }
        private void clearAppCache() {
            try {
                // Delete cache directory
                File cacheDir = getCacheDir();
                deleteDir(cacheDir);

                // Optional: Also delete external cache (if used)
                File externalCacheDir = getExternalCacheDir();
                if (externalCacheDir != null) {
                    deleteDir(externalCacheDir);
                }

                Toast.makeText(this, "Cache cleared successfully", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to clear cache", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }

        private boolean deleteDir(File dir) {
            if (dir != null && dir.isDirectory()) {
                String[] children = dir.list();
                if (children != null) {
                    for (String child : children) {
                        boolean success = deleteDir(new File(dir, child));
                        if (!success) {
                            return false;
                        }
                    }
                }
            }
            return dir != null && dir.delete();
        }

        private void setupBottomNavigation() {
            bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
                @SuppressLint("SetTextI18n")
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.nav_home) {
                        loadFragment(new HomeFragment());
                        toolbarTitle.setText("Home");
                        return true;
                    } else if (id == R.id.nav_area) {
                        loadFragment(new AreaFragment());
                        toolbarTitle.setText("Area");
                        return true;
                    } else if (id == R.id.report_area) {
                        // Navigate to ScannedReportsActivity
                        loadFragment(new ScannedReportsActivity());
                        toolbarTitle.setText("Scanned Reports");
                        return true;
                    } else if (id == R.id.nav_settings) {
                        loadFragment(new SettingsFragment());
                        toolbarTitle.setText("Settings");
                        return true;
                    }
                    return false;
                }
            });
        }
        private void loadFragment(Fragment fragment) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.commit();
        }

        private void logoutUser() {
            View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_logout_confirmation, null);
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
            bottomSheetDialog.setContentView(bottomSheetView);
            bottomSheetDialog.setCancelable(true);
            ImageView ivClose = bottomSheetView.findViewById(R.id.iv_close);
            ivClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
            Button btnCancel = bottomSheetView.findViewById(R.id.btn_cancel);
            Button btnLogout = bottomSheetView.findViewById(R.id.btn_logout);

            btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

            btnLogout.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();

                // Show loading
                ProgressDialogUtil.showProgress(this, "Logging out...");

                // Get device info
                String deviceId = DeviceIdentifier.getDeviceIdentifier(this);
                String deviceName = Build.MANUFACTURER + " " + Build.MODEL;

                // Call logout API
                LogoutRequest request = new LogoutRequest(deviceId, deviceName);
                ApiService api = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
                // Convert request object to JSON string for logging

                String requestBodyJson = new Gson().toJson(request);
                Log.d("Logout", "Request body: " + requestBodyJson);
                Call<ResponseBody> call = api.logout(request);
                Log.d("Logout", "Request URL: " + call.request().url());
                call.enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> innerCall, @NonNull Response<ResponseBody> response) {
                        ProgressDialogUtil.hideProgress();
                        if (response.isSuccessful()) {
                            // To read the response body, you need to use .string()
                            // But this can only be done once.
                            try {
                                String responseBodyString = response.body().string();
                                Log.d("Logout", "Logout successful with body: " + responseBodyString);
                            } catch (IOException e) {
                                Log.e("Logout", "Error reading response body", e);
                            }
                            Log.e("Logout", "Logout successful with code: " + response.code());


                        } else {
                            // You can also read the error body if the request fails
                            Log.e("Logout", "Logout failed with error body: " + response.errorBody());
                            Log.e("Logout", "Logout failed with code: " + response.code());
                        }
                        performFullLogout();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> innerCall, @NonNull Throwable t) {
                        ProgressDialogUtil.hideProgress();
                        Log.e("Logout", "Logout API call failed.", t);
                        // Optional: warn user, but still log out locally
                        Toast.makeText(DeviceNewActivity.this, "Server logout failed. Logging out locally.", Toast.LENGTH_SHORT).show();
                        performFullLogout();
                    }
                });
            });

            bottomSheetDialog.show();
        }

        private void performFullLogout() {
            // Clear main session prefs
            getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            // Clear RFID-specific prefs
            getSharedPreferences("RFID_PREFS", Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            // Navigate to login
            Intent intent = new Intent(DeviceNewActivity.this, LoginRfid.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        private void navigateToLogin() {
            Intent intent = new Intent(DeviceNewActivity.this, LoginRfid.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }        @Override
        public void onBackPressed() {
            if (drawerLayout.isDrawerOpen(navigationView)) {
                drawerLayout.closeDrawer(navigationView);
            } else {
                super.onBackPressed();
            }
        }
    }