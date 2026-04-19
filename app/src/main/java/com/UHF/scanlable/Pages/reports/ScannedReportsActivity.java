package com.UHF.scanlable.Pages.reports;

import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.reports.RfidReportData;
import com.UHF.scanlable.api.reports.RfidReportResponse;
import com.UHF.scanlable.api.reports.ScannedReportModel;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.RetrofitClient;
import com.UHF.scanlable.api.area.AreaResponse;
import com.UHF.scanlable.api.floor.FloorResponse;
import com.UHF.scanlable.api.reports.SendReportRequest;
import com.UHF.scanlable.api.room.RoomListResponse;
import com.UHF.scanlable.utils.PhoneNumberValidator;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScannedReportsActivity extends Fragment {
    private boolean isInSelectionMode = false;

    private RecyclerView recyclerView;
    private ScannedReportAdapter adapter;
    private TextView totalReports;
    private ImageView filterImage;
    private List<ScannedReportModel> reportList;

    // Pagination variables
    private int currentPage = 0;
    private int pageSize = 10;
    private boolean isLoading = false;
    private boolean hasMoreData = true;
    private int totalRecords = 0;
    private boolean isSelectionMode = false;
    private TextView selectionCountText;
    private ImageView cancelSelection;
    private LinearLayout selectionHeader;
    // Filter variables
    private Calendar fromDateCalendar = Calendar.getInstance();
    private Calendar toDateCalendar = Calendar.getInstance();
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private String selectedArea = "";
    private String selectedFloor = "";
    private String selectedRoom = "";
    private String selectedStartDate = "";
    private String selectedEndDate = "";

    private ApiService apiService;
    private ApiService areaFloorApiService;

    // Lists for dropdowns
    private List<AreaResponse.Area> areaList = new ArrayList<>();
    private List<FloorResponse.Area> floorList = new ArrayList<>();
    private List<RoomListResponse> roomList = new ArrayList<>();

    // Adapters for dropdowns
    private ArrayAdapter<String> areaAdapter;
    private ArrayAdapter<String> floorAdapter;
    private ArrayAdapter<String> roomAdapter;

    // UI elements for dynamic visibility
    private TextView floorLabel, roomLabel;
    private Spinner areaSpinner, floorSpinner, roomSpinner;
    private TextView noDataText; // Add this field
    private ImageView emailSend; // ← Must be here

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_scanned_reports, container, false);

        initializeViews(view);
        setupApiServices();
        setupRecyclerView();
        setupClickListeners();
        loadInitialData();

        return view;
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.reports_recycler);
        totalReports = view.findViewById(R.id.total_reports);
        filterImage = view.findViewById(R.id.filter_image);
        noDataText = view.findViewById(R.id.no_data_text); // 👈 Add this

        emailSend = view.findViewById(R.id.email_send); // ✅ Correct place
        selectionHeader = view.findViewById(R.id.selection_header);
        selectionCountText = view.findViewById(R.id.selection_count);
        cancelSelection = view.findViewById(R.id.cancel_selection);

        reportList = new ArrayList<>();
    }
    @Override
    public void onResume() {
        super.onResume();
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Simply select the Area item in bottom navigation
                if (getActivity() != null) {
                    BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_area);
                    }
                }
            }
        });
    }

    private void setupApiServices() {
        // Initialize Retrofit service for RFID reports
        retrofit2.Retrofit retrofit = com.UHF.scanlable.api.auth.AssetMobileRetrofitClient.getRetrofitInstance(Allvalues.Token);
        apiService = retrofit.create(ApiService.class);

        // Initialize separate Retrofit service for area/floor/room APIs
        retrofit2.Retrofit areaFloorRetrofit = RetrofitClient.getRetrofitInstance(Allvalues.Token);
        areaFloorApiService = areaFloorRetrofit.create(ApiService.class);
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        adapter = new ScannedReportAdapter(getContext(), reportList);
        adapter.setOnSelectionChangeListener(new ScannedReportAdapter.OnSelectionChangeListener() {
            @Override
            public void onSelectionChanged(int selectedCount) {
                updateSelectionUI(selectedCount);
            }

            @Override
            public void onSelectionModeChanged(boolean isSelectionMode) {
                ScannedReportsActivity.this.isInSelectionMode = isSelectionMode;
                updateSelectionModeUI(isSelectionMode);
            }
        });
        recyclerView.setAdapter(adapter);

        // Add scroll listener for pagination
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                    if (!isLoading && hasMoreData) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                                && firstVisibleItemPosition >= 0) {
                            loadMoreData();
                        }
                    }
                }
            }
        });
    }

    private void updateSelectionUI(int selectedCount) {
        if (selectionCountText != null) {
            selectionCountText.setText(selectedCount + " selected");
        }

        // Update email icon based on selection
        if (emailSend != null) {
            if (selectedCount > 0) {
                emailSend.setImageResource(R.drawable.email); // Create this drawable
                emailSend.setColorFilter(getResources().getColor(android.R.color.holo_blue_dark));
            } else {
                emailSend.setImageResource(R.drawable.email);
                emailSend.clearColorFilter();
            }
        }
    }

    private void updateSelectionModeUI(boolean isSelectionMode) {
        if (selectionHeader != null) {
            selectionHeader.setVisibility(isSelectionMode ? View.VISIBLE : View.GONE);
        }

        if (totalReports != null) {
            totalReports.setVisibility(isSelectionMode ? View.GONE : View.VISIBLE);
        }

        // Update filter icon
        if (filterImage != null) {
            if (isSelectionMode) {
                filterImage.setImageResource(R.drawable.ic_close); // Cancel icon
                filterImage.setColorFilter(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                filterImage.setImageResource(R.drawable.filter);
                filterImage.clearColorFilter();
            }
        }
    }

    private void exitSelectionMode() {
        adapter.setSelectionMode(false);
        isInSelectionMode = false;
        updateSelectionModeUI(false);
    }

    // Update your click listeners
    private void setupClickListeners() {
        if (filterImage != null) {
            filterImage.setOnClickListener(v -> {
                if (isInSelectionMode) {
                    exitSelectionMode();
                } else {
                    showFilterBottomSheet();
                }
            });
        }

        if (emailSend != null) {
            emailSend.setOnClickListener(v -> {
                if (isInSelectionMode) {
                    // Send selected reports
                    sendSelectedReports();
                } else {
                    showEmailSendBottomSheet();
                }
            });
        }

        // Cancel selection
        if (cancelSelection != null) {
            cancelSelection.setOnClickListener(v -> exitSelectionMode());
        }
    }

    private void sendSelectedReports() {
        List<Integer> selectedReportIds = adapter.getSelectedReportIds();
        if (selectedReportIds.isEmpty()) {
            Toast.makeText(getContext(), "No reports selected", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("SendReport", "Sending selected report IDs: " + selectedReportIds);
        showEmailSendBottomSheetForSelected(selectedReportIds);
    }
    private void showEmailSendBottomSheetForSelected(List<Integer> selectedReportIds) {
        // Your existing email bottom sheet code, but make sure to use selectedReportIds
        showEmailSendBottomSheet(); // This will now use the selected IDs
    }

    private void showEmailSendBottomSheet() {
        List<Integer> selectedKeys = adapter.getSelectedReportIds();

        if (getContext() == null) return;
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_email, null);
        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
        LinearLayout inputsContainer = bottomSheetView.findViewById(R.id.inputs_container);
        ImageView closeBtn = bottomSheetView.findViewById(R.id.close_button);
        ImageView addPhoneBtn = bottomSheetView.findViewById(R.id.add_phone_button);
        ImageView addEmailBtn = bottomSheetView.findViewById(R.id.add_email_button);
        Button sendBtn = bottomSheetView.findViewById(R.id.send_button);

        // Add initial email field
        addEmailInputField(inputsContainer);

        closeBtn.setOnClickListener(v -> bottomSheetDialog.dismiss());
        addPhoneBtn.setOnClickListener(v -> addPhoneInputField(inputsContainer));
        addEmailBtn.setOnClickListener(v -> addEmailInputField(inputsContainer));

        sendBtn.setOnClickListener(v -> {
            if (getContext() == null) return;

            // 👇 Validate inputs first
            List<String> emails = new ArrayList<>();
            List<String> fullPhones = new ArrayList<>();
            for (int i = 0; i < inputsContainer.getChildCount(); i++) {
                View wrapper = inputsContainer.getChildAt(i);
                if (!(wrapper instanceof LinearLayout)) continue;
                LinearLayout layout = (LinearLayout) wrapper;
                if (layout.getChildCount() == 0) continue;
                View firstChild = layout.getChildAt(0);
                if (firstChild instanceof EditText) {
                    String email = ((EditText) firstChild).getText().toString().trim();
                    if (!email.isEmpty()) {
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            Toast.makeText(getContext(), "Invalid email: " + email, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        emails.add(email);
                    } else if(email.isEmpty()){
                        Toast.makeText(getContext(), "Email cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else if (firstChild instanceof LinearLayout) {
                    LinearLayout phoneRow = (LinearLayout) firstChild;
                    if (phoneRow.getChildCount() >= 2) {
                        View spinnerView = phoneRow.getChildAt(0);
                        View editTextView = phoneRow.getChildAt(1);
                        if (spinnerView instanceof Spinner && editTextView instanceof EditText) {
                            Spinner spinner = (Spinner) spinnerView;
                            EditText phoneEt = (EditText) editTextView;
                            String rawNumber = phoneEt.getText().toString().trim();
                            if (rawNumber.isEmpty()) {
                                Toast.makeText(getContext(), "Phone number cannot be empty", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            String displayCode = spinner.getSelectedItem().toString().trim();

                            if (!PhoneNumberValidator.isValidPhoneNumber(getContext(), displayCode, rawNumber)) {
                                Toast.makeText(getContext(), "Invalid phone number for " + displayCode, Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String countryCode = PhoneNumberValidator.extractNumericCode(displayCode);
                            String fullNumber = countryCode + rawNumber;
                            fullPhones.add(fullNumber);
                        }
                    }
                }
            }

            if (emails.isEmpty() && fullPhones.isEmpty()) {
                Toast.makeText(getContext(), "Add valid recipient", Toast.LENGTH_SHORT).show();
                return;
            }

            // 👇 SHOW LOADER & DISABLE BUTTON
            ProgressBar progressLoader = bottomSheetView.findViewById(R.id.progress_loader);
            progressLoader.setVisibility(View.VISIBLE);
            sendBtn.setText(" ");
            sendBtn.setEnabled(false);
            addPhoneBtn.setEnabled(false);
            addEmailBtn.setEnabled(false);

            // ✅ Create request with selected keys IN THE CONSTRUCTOR
            SendReportRequest request = new SendReportRequest(
                    emails,
                    fullPhones,
                    selectedArea.isEmpty() ? "0" : selectedArea,
                    selectedFloor.isEmpty() ? "0" : selectedFloor,
                    selectedRoom.isEmpty() ? "0" : selectedRoom,
                    selectedStartDate,
                    selectedEndDate,
                    selectedKeys  // ✅ This should set SelectedReportIds in constructor
            );

            // Log the request body BEFORE making the call
            Log.d("SendReport", "Request Body: " + new Gson().toJson(request));
            Log.d("SendReport", "Selected IDs: " + selectedKeys);

            // ✅ Debug: Check what's actually in the request object
            Log.d("SendReport", "Request SelectedReportIds: " + request.getSelectedReportIds());
            Log.d("SendReport", "Request SelectedReportIds size: " + (request.getSelectedReportIds() != null ? request.getSelectedReportIds().size() : "null"));

            Call<ResponseBody> call = apiService.sendScannerReport(request);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    // 👇 HIDE LOADER & RE-ENABLE BUTTON
                    progressLoader.setVisibility(View.GONE);
                    sendBtn.setEnabled(true);
                    sendBtn.setText("Send");
                    addPhoneBtn.setEnabled(true);
                    addEmailBtn.setEnabled(true);
                    Log.d("SendReport", "URL:ss " + call.request().url());

                    if (response.isSuccessful()) {
                        // Use Application context for Toast to avoid leaks
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Report sent successfully!", Toast.LENGTH_SHORT).show();
                        }

                        // ✅ Full lifecycle safety check
                        if (isAdded() && !isRemoving() && !isDetached() && getActivity() != null && !getActivity().isFinishing()) {
                            bottomSheetDialog.dismiss();

                            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                            if (bottomNav != null && bottomNav.getVisibility() == View.VISIBLE) {
                                bottomNav.setSelectedItemId(R.id.nav_area);
                            }
                        }
                    } else {
                        String errorMsg = "Unknown error";
                        try {
                            if (response.errorBody() != null) {
                                errorMsg = response.errorBody().string();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                        Log.e("SendReport", "API Error: " + errorMsg);
                        Log.e("SendReport", "API Request Body: " + new Gson().toJson(call.request().body()));

                        Toast.makeText(getContext(), "Failed to send report", Toast.LENGTH_LONG).show();
                        // ❌ Do NOT dismiss — let user retry
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    Log.e("SendReport", "API Request Body: " + new Gson().toJson(call.request().body()));
                    // 👇 HIDE LOADER & RE-ENABLE BUTTON
                    progressLoader.setVisibility(View.GONE);
                    sendBtn.setEnabled(true);
                    sendBtn.setText("Send");
                    addPhoneBtn.setEnabled(true);
                    addEmailBtn.setEnabled(true);
                    Log.e("SendReport", "Network failure", t);
                    Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    // ❌ Do NOT dismiss — let user retry
                }
            });
        });
    }    private List<String> collectAndValidateRecipients(LinearLayout container) {
        List<String> recipients = new ArrayList<>();
        for (int i = 0; i < container.getChildCount(); i++) {
            View wrapper = container.getChildAt(i);
            if (!(wrapper instanceof LinearLayout)) continue;

            LinearLayout layout = (LinearLayout) wrapper;
            if (layout.getChildCount() == 0) continue;

            View firstChild = layout.getChildAt(0);

            if (firstChild instanceof EditText) {
                // Email field
                String email = ((EditText) firstChild).getText().toString().trim();

                if (!email.isEmpty()) {
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(getContext(), "Invalid email: " + email, Toast.LENGTH_SHORT).show();
                        return null;
                    }

                    recipients.add(email);
                }
            } else if (firstChild instanceof LinearLayout) {
                // Phone row: [LinearLayout [Spinner + EditText] ]
                LinearLayout phoneRow = (LinearLayout) firstChild;
                if (phoneRow.getChildCount() >= 2 && phoneRow.getChildAt(1) instanceof EditText) {
                    Spinner countryCodeSpinner = (Spinner) phoneRow.getChildAt(0);
                    EditText phoneField = (EditText) phoneRow.getChildAt(1);

                    String countryCode = countryCodeSpinner.getSelectedItem().toString();
                    String number = phoneField.getText().toString().trim();

                    if (!number.isEmpty()) {
                        // Validate phone number format (simple check for now)
                        if (!number.matches("\\d{6,15}")) {
                            Toast.makeText(getContext(), "Invalid phone: " + number, Toast.LENGTH_SHORT).show();
                            return null;
                        }

                        // Extract numeric country code (e.g., from "+91 (IN)" to "91")
                        // E.g., from "+91 (IN)" to "91"
                        String numericCountryCode = countryCode.replaceAll("[^\\d]", "");
                        // Handle cases like "+1 (US)" -> "1", "+91 (IN)" -> "91"

                        String formattedNumber = numericCountryCode + number;
                        recipients.add(formattedNumber);
                    }
                }
            }
        }
        return recipients;
    }
    private void addEmailInputField(LinearLayout container) {
        LinearLayout wrapper = new LinearLayout(getContext());
        wrapper.setOrientation(LinearLayout.HORIZONTAL);
        wrapper.setGravity(Gravity.CENTER_VERTICAL);

        EditText emailField = new EditText(getContext());
        emailField.setHint("Enter email address");
        emailField.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailField.setBackgroundResource(R.drawable.edittext_background);
        emailField.setPadding(32, 24, 32, 24);
        emailField.setTextSize(16);
        emailField.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));

        ImageView removeBtn = new ImageView(getContext());
        removeBtn.setImageResource(R.drawable.ic_close);
        removeBtn.setId(R.id.remove_button);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        removeBtn.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        removeParams.setMarginStart((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
        removeBtn.setLayoutParams(removeParams);

        removeBtn.setOnClickListener(v -> {
            container.removeView(wrapper);
            updateRemoveButtonVisibility(container);
        });

        wrapper.addView(emailField);
        wrapper.addView(removeBtn);

        LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        wrapperParams.bottomMargin = margin;
        wrapper.setLayoutParams(wrapperParams);

        container.addView(wrapper);
        updateRemoveButtonVisibility(container);
    }
    private void addPhoneInputField(LinearLayout container) {

        LinearLayout wrapper = new LinearLayout(getContext());
        wrapper.setOrientation(LinearLayout.HORIZONTAL);
        wrapper.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout phoneRow = new LinearLayout(getContext());
        phoneRow.setOrientation(LinearLayout.HORIZONTAL);
        phoneRow.setGravity(Gravity.CENTER_VERTICAL);
        phoneRow.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        phoneRow.setBackgroundResource(R.drawable.edittext_background);

        Spinner countryCodeSpinner = new Spinner(getContext());
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.country_codes,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countryCodeSpinner.setAdapter(adapter);
        countryCodeSpinner.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        countryCodeSpinner.setPadding(32, 24, 16, 24);
        countryCodeSpinner.setBackground(null);

        EditText phoneField = new EditText(getContext());
        phoneField.setHint("Enter phone number");
        phoneField.setInputType(InputType.TYPE_CLASS_NUMBER); // Only numbers
        phoneField.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        phoneField.setBackground(null);
        phoneField.setPadding(16, 24, 32, 24);
        phoneField.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        // Add TextWatcher to restrict input length based on country
        countryCodeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCountry = parent.getItemAtPosition(position).toString();
                int maxLength = PhoneNumberValidator.getMaxAllowedLength(selectedCountry);

                // Set filters to restrict input length
                InputFilter[] filters = new InputFilter[1];
                filters[0] = new InputFilter.LengthFilter(maxLength);
                phoneField.setFilters(filters);

                // If it's a fixed-length country, update hint to show required digits
                if (PhoneNumberValidator.hasFixedLength(selectedCountry)) {
                    phoneField.setHint("Enter " + maxLength + " digit phone number");
                } else {
                    phoneField.setHint("Enter phone number");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Set initial filter for default country
        String defaultCountry = countryCodeSpinner.getSelectedItem().toString();
        int defaultMaxLength = PhoneNumberValidator.getMaxAllowedLength(defaultCountry);
        InputFilter[] initialFilters = new InputFilter[1];
        initialFilters[0] = new InputFilter.LengthFilter(defaultMaxLength);
        phoneField.setFilters(initialFilters);

        phoneRow.addView(countryCodeSpinner);
        phoneRow.addView(phoneField);

        ImageView removeBtn = new ImageView(getContext());
        removeBtn.setImageResource(R.drawable.ic_close);
        removeBtn.setId(R.id.remove_button);
        int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        removeBtn.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        removeParams.setMarginStart((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
        removeBtn.setLayoutParams(removeParams);

        removeBtn.setOnClickListener(v -> {
            container.removeView(wrapper);
            updateRemoveButtonVisibility(container);
        });

        wrapper.addView(phoneRow);
        wrapper.addView(removeBtn);

        LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        wrapperParams.bottomMargin = margin;
        wrapper.setLayoutParams(wrapperParams);

        container.addView(wrapper);
        updateRemoveButtonVisibility(container);
    }


    private void sendReportViaEmailOrSMS(String recipient) {
        // Example: Open email intent
        if (recipient.contains("@")) {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + recipient));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Scanner Report");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Here is your scanned report data.");
            try {
                startActivity(Intent.createChooser(emailIntent, "Send via"));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(getContext(), "No email app found", Toast.LENGTH_SHORT).show();
            }
        } else {
            // SMS
            Intent smsIntent = new Intent(Intent.ACTION_VIEW);
            smsIntent.setType("vnd.android-dir/mms-sms");
            smsIntent.putExtra("address", recipient);
            smsIntent.putExtra("sms_body", "Here is your scanned report data.");
            try {
                startActivity(Intent.createChooser(smsIntent, "Send via"));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(getContext(), "No SMS app found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateRemoveButtonVisibility(LinearLayout container) {
        boolean shouldShowRemove = container.getChildCount() > 1;
        for (int i = 0; i < container.getChildCount(); i++) {
            View wrapper = container.getChildAt(i);
            if (wrapper instanceof LinearLayout) {
                // Find the remove button inside the wrapper
                ImageView removeBtn = wrapper.findViewById(R.id.remove_button);
                if (removeBtn != null) {
                    removeBtn.setVisibility(shouldShowRemove ? View.VISIBLE : View.GONE);
                }
            }
        }
    }
    private void loadInitialData() {
        currentPage = 0;
        reportList.clear();
        adapter.notifyDataSetChanged();
        hasMoreData = true;
        loadMoreData();
    }

    private void loadMoreData() {
        if (isLoading || !hasMoreData) return;

        isLoading = true;
        int start = currentPage * pageSize;

        Call<RfidReportResponse> call = apiService.getRfidReport(
                1, // draw
                start,
                pageSize,
                "", // searchValue
                selectedStartDate, // startDate
                selectedEndDate, // endDate
                selectedArea, // areaId
                selectedFloor, // floorId
                selectedRoom  // roomId
        );

        call.enqueue(new Callback<RfidReportResponse>() {
            @Override
            public void onResponse(Call<RfidReportResponse> call, Response<RfidReportResponse> response) {
                // Log request body
                Log.d("ScannedReports", "Request Body:send " + new Gson().toJson(call.request().body()));

                isLoading = false;
                Log.d("ScannedReports", "URL: " + call.request().url());
                if (response.isSuccessful() && response.body() != null) {
                    // Log success response JSON
                    Log.d("ScannedReports", "Success Response JSON: " + new Gson().toJson(response.body()));
                    RfidReportResponse apiResponse = response.body();

                    totalRecords = apiResponse.getRecordsFiltered();
                    totalReports.setText("Total Scanned Reports: " + totalRecords);

                    List<RfidReportData> newData = apiResponse.getData();

                    if (currentPage == 0) {
                        // First page: clear old data
                        reportList.clear();
                    }

                    if (newData != null && !newData.isEmpty()) {
                        List<ScannedReportModel> newReports = convertToScannedReportModel(newData);
                        reportList.addAll(newReports);
                        currentPage++;
                        hasMoreData = reportList.size() < totalRecords;
                    } else {
                        hasMoreData = false;
                    }

                    adapter.notifyDataSetChanged();

                    // 👇 Show/hide "No data" message
                    if (reportList.isEmpty()) {
                        noDataText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        noDataText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }

                } else {
                    // Handle API error
                    hasMoreData = false;
                    if (currentPage == 0) {
                        reportList.clear();
                        adapter.notifyDataSetChanged();
                        noDataText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }
                    Log.e("ScannedReports", "API call failed: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<RfidReportResponse> call, Throwable t) {
                isLoading = false;
                Log.e("ScannedReports", "API call failed: " + t.getMessage());
                if (currentPage == 0) {
                    reportList.clear();
                    adapter.notifyDataSetChanged();
                    noDataText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            }
        });
    }

    private List<ScannedReportModel> convertToScannedReportModel(List<RfidReportData> apiData) {
        List<ScannedReportModel> result = new ArrayList<>();

        for (RfidReportData item : apiData) {
            try {
                String formattedDate = formatDateForDisplay(item.getCreatedDate());

                int count = 0;
                try {
                    count = Integer.parseInt(item.getDetailsCount());
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                    count = 0;
                }

                // Debug log to see what data we're getting from API
                Log.d("DataConversion",
                        "UniqueReportKey: " + item.getUniqueReportKey() +
                                ", Action: " + item.getAction() +
                                ", Area: " + item.getAreaName() +
                                ", Count: " + count);

                ScannedReportModel model = new ScannedReportModel(
                        item.getUniqueReportKey(),
                        formattedDate,
                        item.getAreaName(),
                        count,
                        item.getAction() // This should contain the report ID
                );

                // Log what was parsed
                Log.d("DataConversion",
                        "Parsed ReportId: " + model.getReportId() +
                                " from Action: " + item.getAction());

                result.add(model);
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ScannedReports", "Error converting item: " + e.getMessage());
            }
        }

        return result;
    }    private int findAreaPositionById(String areaId) {
        if (areaId.isEmpty()) return 0;
        for (int i = 0; i < areaList.size(); i++) {
            if (String.valueOf(areaList.get(i).getAreaId()).equals(areaId)) {
                return i + 1; // +1 because "All Areas" is at index 0
            }
        }
        return 0;
    }

    private int findFloorPositionById(String floorId) {
        if (floorId.isEmpty()) return 0;
        for (int i = 0; i < floorList.size(); i++) {
            if (String.valueOf(floorList.get(i).getFloorId()).equals(floorId)) {
                return i + 1;
            }
        }
        return 0;
    }

    private int findRoomPositionById(String roomId) {
        if (roomId.isEmpty()) return 0;
        for (int i = 0; i < roomList.size(); i++) {
            if (String.valueOf(roomList.get(i).getRoomID()).equals(roomId)) {
                return i + 1;
            }
        }
        return 0;
    }
    private String formatDateForDisplay(String apiDate) {
        try {
            String[] mainParts = apiDate.split(" ");
            if (mainParts.length >= 3) {
                String datePart = mainParts[0];
                String timePart = mainParts[1];
                String amPm = mainParts[2];

                String[] dateParts = datePart.split("-");
                if (dateParts.length == 3) {
                    String day = dateParts[0];
                    String month = dateParts[1];
                    String year = dateParts[2];

                    String monthName = getMonthName(Integer.parseInt(month));
                    String simpleTime = timePart.substring(0, 5);

                    return "Scanned Date : " + monthName + " " + day + ", " + year + " | " + simpleTime + " " + amPm;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Scanned Date : " + apiDate;
    }

    private String getMonthName(int month) {
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        if (month >= 1 && month <= 12) {
            return monthNames[month - 1];
        }
        return "Unknown";
    }

    private void showFilterBottomSheet() {
        if (getContext() == null) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);
        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();

        initializeBottomSheetViews(bottomSheetView, bottomSheetDialog);
    }

    private void initializeBottomSheetViews(View bottomSheetView, BottomSheetDialog bottomSheetDialog) {
        TextView fromDateText = bottomSheetView.findViewById(R.id.from_date_text);
        TextView toDateText = bottomSheetView.findViewById(R.id.to_date_text);
        LinearLayout fromDateContainer = bottomSheetView.findViewById(R.id.from_date_container);
        LinearLayout toDateContainer = bottomSheetView.findViewById(R.id.to_date_container);

        areaSpinner = bottomSheetView.findViewById(R.id.area_spinner);
        floorSpinner = bottomSheetView.findViewById(R.id.floor_spinner);
        roomSpinner = bottomSheetView.findViewById(R.id.room_spinner);

        floorLabel = bottomSheetView.findViewById(R.id.floor_label);
        roomLabel = bottomSheetView.findViewById(R.id.room_label);

        Button btnClear = bottomSheetView.findViewById(R.id.btn_clear);
        Button btnApply = bottomSheetView.findViewById(R.id.btn_apply);
        ImageView closeButton = bottomSheetView.findViewById(R.id.close_button);

        setupAreaSpinner(areaSpinner);
        setupFloorSpinner(floorSpinner);
        setupRoomSpinner(roomSpinner);

        // Set up date pickers
        setupDatePicker(fromDateContainer, fromDateText, fromDateCalendar, "Select From Date");
        setupDatePicker(toDateContainer, toDateText, toDateCalendar, "Select To Date");

        // Restore current filter state in date fields
        if (!selectedStartDate.isEmpty()) {
            fromDateText.setText(dateFormatter.format(fromDateCalendar.getTime()));
            fromDateText.setTextColor(getResources().getColor(android.R.color.black));
        } else {
            fromDateText.setText("Select from date");
            fromDateText.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }

        if (!selectedEndDate.isEmpty()) {
            toDateText.setText(dateFormatter.format(toDateCalendar.getTime()));
            toDateText.setTextColor(getResources().getColor(android.R.color.black));
        } else {
            toDateText.setText("Select to date");
            toDateText.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }

        // Load dropdowns
        loadAreasWithSelection(areaSpinner);
        loadFloorsWithSelection(floorSpinner);

        // Set up listeners
        areaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    hideFloorDropdown();
                    hideRoomDropdown();
                } else {
                    String selectedAreaName = (String) parent.getItemAtPosition(position);
                    if ("Floor".equalsIgnoreCase(selectedAreaName)) {
                        floorLabel.setVisibility(View.VISIBLE);
                        floorSpinner.setVisibility(View.VISIBLE);
                        floorSpinner.setSelection(0);
                        hideRoomDropdown();
                        loadFloorsWithSelection(floorSpinner); // reload floors if needed
                    } else {
                        hideFloorDropdown();
                        hideRoomDropdown();
                    }
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        floorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && floorList.size() > position - 1) {
                    FloorResponse.Area selectedFloor = floorList.get(position - 1);
                    loadRooms(roomSpinner, selectedFloor.getFloorId());
                    showRoomDropdown();
                } else {
                    hideRoomDropdown();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        closeButton.setOnClickListener(v -> bottomSheetDialog.dismiss());
        btnClear.setOnClickListener(v -> clearFilters(fromDateText, toDateText, areaSpinner, floorSpinner, roomSpinner, bottomSheetDialog));
        btnApply.setOnClickListener(v -> applyFilters(areaSpinner, floorSpinner, roomSpinner, bottomSheetDialog));
    }
    // ... (keep all the helper methods like showFloorDropdown, hideFloorDropdown, setupSpinners, etc.)
    // These methods remain the same as in your original Activity
    private void loadAreasWithSelection(Spinner areaSpinner) {
        Call<AreaResponse> call = areaFloorApiService.getAreas();
        call.enqueue(new Callback<AreaResponse>() {
            @Override
            public void onResponse(Call<AreaResponse> call, Response<AreaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    areaList.clear();
                    areaAdapter.clear();
                    areaAdapter.add("All Areas");
                    areaList.addAll(response.body().getResponses());
                    for (AreaResponse.Area area : areaList) {
                        areaAdapter.add(area.getAreaName());
                    }

                    // 👇 Restore selection AFTER data is loaded
                    int areaPos = findAreaPositionById(selectedArea);
                    areaSpinner.setSelection(areaPos);

                    // If area was "Floor", show floor dropdown
                    if (areaPos > 0 && areaPos - 1 < areaList.size()) {
                        String areaName = areaList.get(areaPos - 1).getAreaName();
                        if ("Floor".equalsIgnoreCase(areaName)) {
                            floorLabel.setVisibility(View.VISIBLE);
                            floorSpinner.setVisibility(View.VISIBLE);
                            loadFloorsWithSelection(floorSpinner);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<AreaResponse> call, Throwable t) {
                Log.e("ScannedReports", "Error loading areas", t);
            }
        });
    }

    private void loadFloorsWithSelection(Spinner floorSpinner) {
        Call<FloorResponse> call = areaFloorApiService.getFloors();
        call.enqueue(new Callback<FloorResponse>() {
            @Override
            public void onResponse(Call<FloorResponse> call, Response<FloorResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    floorList.clear();
                    floorAdapter.clear();
                    floorAdapter.add("All Floors");
                    floorList.addAll(response.body().getResponses());
                    for (FloorResponse.Area floor : floorList) {
                        floorAdapter.add(floor.getAreaName());
                    }

                    // 👇 Restore floor selection
                    int floorPos = findFloorPositionById(selectedFloor);
                    floorSpinner.setSelection(floorPos);

                    // If floor selected, load rooms
                    if (floorPos > 0 && floorPos - 1 < floorList.size()) {
                        FloorResponse.Area selectedFloor = floorList.get(floorPos - 1);
                        loadRoomsForSelection(selectedFloor.getFloorId());
                    }
                }
            }

            @Override
            public void onFailure(Call<FloorResponse> call, Throwable t) {
                Log.e("ScannedReports", "Error loading floors", t);
            }
        });
    }

    private void loadRoomsForSelection(int floorId) {
        Call<List<RoomListResponse>> call = areaFloorApiService.getRoomListInFloor(floorId);
        call.enqueue(new Callback<List<RoomListResponse>>() {
            @Override
            public void onResponse(Call<List<RoomListResponse>> call, Response<List<RoomListResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    roomList.clear();
                    roomAdapter.clear();
                    roomAdapter.add("All Rooms");
                    roomList.addAll(response.body());
                    for (RoomListResponse room : roomList) {
                        roomAdapter.add(room.getRoomNumber());
                    }

                    // 👇 Restore room selection
                    int roomPos = findRoomPositionById(selectedRoom);
                    roomSpinner.setSelection(roomPos);
                }
            }

            @Override
            public void onFailure(Call<List<RoomListResponse>> call, Throwable t) {
                Log.e("ScannedReports", "Error loading rooms", t);
            }
        });
    }
    private void showFloorDropdown() {
        if (floorLabel != null && floorSpinner != null) {
            floorLabel.setVisibility(View.VISIBLE);
            floorSpinner.setVisibility(View.VISIBLE);
        }
    }

    private void hideFloorDropdown() {
        if (floorLabel != null && floorSpinner != null) {
            floorLabel.setVisibility(View.GONE);
            floorSpinner.setVisibility(View.GONE);
            floorSpinner.setSelection(0);
        }
    }

    private void showRoomDropdown() {
        if (roomLabel != null && roomSpinner != null) {
            roomLabel.setVisibility(View.VISIBLE);
            roomSpinner.setVisibility(View.VISIBLE);
        }
    }

    private void hideRoomDropdown() {
        if (roomLabel != null && roomSpinner != null) {
            roomLabel.setVisibility(View.GONE);
            roomSpinner.setVisibility(View.GONE);
            roomSpinner.setSelection(0);
        }
    }

    private void setupAreaSpinner(Spinner areaSpinner) {
        areaAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<String>());
        areaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        areaSpinner.setAdapter(areaAdapter);
    }

    private void setupFloorSpinner(Spinner floorSpinner) {
        floorAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<String>());
        floorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        floorSpinner.setAdapter(floorAdapter);
    }

    private void setupRoomSpinner(Spinner roomSpinner) {
        roomAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new ArrayList<String>());
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomSpinner.setAdapter(roomAdapter);
    }

    private void loadAreas(Spinner areaSpinner) {
        Call<AreaResponse> call = areaFloorApiService.getAreas();
        call.enqueue(new Callback<AreaResponse>() {
            @Override
            public void onResponse(Call<AreaResponse> call, Response<AreaResponse> response) {
                Log.d("ScannedReports", "URL: " + call.request().url());
                if (response.isSuccessful() && response.body() != null) {
                    areaList.clear();
                    areaAdapter.clear();

                    areaAdapter.add("All Areas");
                    areaList.addAll(response.body().getResponses());
                    for (AreaResponse.Area area : areaList) {
                        areaAdapter.add(area.getAreaName());
                    }

                    areaSpinner.setSelection(0);
                } else {
                    Log.e("ScannedReports", "Failed to load areas: " + response.message() + " for URL: " + call.request().url());
                }
            }

            @Override
            public void onFailure(Call<AreaResponse> call, Throwable t) {
                Log.e("ScannedReports", "Error loading areas: " + t.getMessage() + " for URL: " + call.request().url());
            }
        });
    }

    private void loadFloors(Spinner floorSpinner) {
        Call<FloorResponse> call = areaFloorApiService.getFloors();
        call.enqueue(new Callback<FloorResponse>() {
            @Override
            public void onResponse(Call<FloorResponse> call, Response<FloorResponse> response) {
                Log.d("ScannedReports", "URL: " + call.request().url());
                if (response.isSuccessful() && response.body() != null) {
                    floorList.clear();
                    floorAdapter.clear();

                    floorAdapter.add("All Floors");
                    floorList.addAll(response.body().getResponses());
                    for (FloorResponse.Area floor : floorList) {
                        floorAdapter.add(floor.getAreaName());
                    }

                    floorSpinner.setSelection(0);
                } else {
                    Log.e("ScannedReports", "Failed to load floors: " + response.message() + " for URL: " + call.request().url());
                }
            }

            @Override
            public void onFailure(Call<FloorResponse> call, Throwable t) {
                Log.e("ScannedReports", "Error loading floors: " + t.getMessage() + " for URL: " + call.request().url());
            }
        });
    }

    private void loadRooms(Spinner roomSpinner, int floorId) {
        Call<List<RoomListResponse>> call = areaFloorApiService.getRoomListInFloor(floorId);
        call.enqueue(new Callback<List<RoomListResponse>>() {
            @Override
            public void onResponse(Call<List<RoomListResponse>> call, Response<List<RoomListResponse>> response) {
                Log.d("ScannedReports", "URL: " + call.request().url());
                if (response.isSuccessful() && response.body() != null) {
                    roomList.clear();
                    roomAdapter.clear();

                    roomAdapter.add("All Rooms");
                    roomList.addAll(response.body());
                    for (RoomListResponse room : roomList) {
                        roomAdapter.add(room.getRoomNumber());
                    }

                    roomSpinner.setSelection(0);
                } else {
                    Log.e("ScannedReports", "Failed to load rooms: " + response.message() + " for URL: " + call.request().url());
                }
            }

            @Override
            public void onFailure(Call<List<RoomListResponse>> call, Throwable t) {
                Log.e("ScannedReports", "Error loading rooms: " + t.getMessage() + " for URL: " + call.request().url());
            }
        });
    }

    private void setupDatePicker(LinearLayout container, TextView textView, Calendar calendar, String title) {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateInView(textView, calendar);
        };

        container.setOnClickListener(v -> {
            new DatePickerDialog(
                    requireContext(),
                    R.style.CustomDatePickerTheme,
                    dateSetListener,
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private void updateDateInView(TextView textView, Calendar calendar) {
        textView.setText(dateFormatter.format(calendar.getTime()));
        textView.setTextColor(getResources().getColor(android.R.color.black));
    }

    private void clearFilters(TextView fromDate, TextView toDate, Spinner areaSpinner, Spinner floorSpinner, Spinner roomSpinner, BottomSheetDialog bottomSheetDialog) {
        fromDate.setText("Select from date");
        fromDate.setTextColor(getResources().getColor(android.R.color.darker_gray));
        toDate.setText("Select to date");
        toDate.setTextColor(getResources().getColor(android.R.color.darker_gray));
        areaSpinner.setSelection(0);
        floorSpinner.setSelection(0);
        roomSpinner.setSelection(0);
        fromDateCalendar = Calendar.getInstance();
        toDateCalendar = Calendar.getInstance();

        hideFloorDropdown();
        hideRoomDropdown();

        selectedArea = "";
        selectedFloor = "";
        selectedRoom = "";
        selectedStartDate = "";
        selectedEndDate = "";

        loadInitialData();
        bottomSheetDialog.dismiss();
    }

    private void applyFilters(Spinner areaSpinner, Spinner floorSpinner, Spinner roomSpinner, BottomSheetDialog bottomSheetDialog) {
        int areaPosition = areaSpinner.getSelectedItemPosition();
        int floorPosition = floorSpinner.getSelectedItemPosition();
        int roomPosition = roomSpinner.getSelectedItemPosition();

        if (areaPosition > 0 && areaList.size() > areaPosition - 1) {
            selectedArea = String.valueOf(areaList.get(areaPosition - 1).getAreaId());
        } else {
            selectedArea = "";
        }

        if (floorSpinner.getVisibility() == View.VISIBLE && floorPosition > 0 && floorList.size() > floorPosition - 1) {
            selectedFloor = String.valueOf(floorList.get(floorPosition - 1).getFloorId());
        } else {
            selectedFloor = "";
        }

        if (roomSpinner.getVisibility() == View.VISIBLE && roomPosition > 0 && roomList.size() > roomPosition - 1) {
            selectedRoom = String.valueOf(roomList.get(roomPosition - 1).getRoomID());
        } else {
            selectedRoom = "";
        }

        if (!fromDateCalendar.equals(Calendar.getInstance())) {
            selectedStartDate = apiDateFormat.format(fromDateCalendar.getTime());
        } else {
            selectedStartDate = "";
        }

        if (!toDateCalendar.equals(Calendar.getInstance())) {
            selectedEndDate = apiDateFormat.format(toDateCalendar.getTime());
        } else {
            selectedEndDate = "";
        }
        if (!selectedStartDate.isEmpty()) {
            try {
                fromDateCalendar.setTime(apiDateFormat.parse(selectedStartDate));
            } catch (Exception e) {
                fromDateCalendar = Calendar.getInstance();
            }
        }

        if (!selectedEndDate.isEmpty()) {
            try {
                toDateCalendar.setTime(apiDateFormat.parse(selectedEndDate));
            } catch (Exception e) {
                toDateCalendar = Calendar.getInstance();
            }
        }


        loadInitialData();
        bottomSheetDialog.dismiss();
    }
}