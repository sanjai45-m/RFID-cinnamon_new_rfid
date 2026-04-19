package com.UHF.scanlable.api.reports.details_page;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.AssetMobileRetrofitClient;
import com.UHF.scanlable.api.reports.ReportDetailsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RfidDetailsActivity extends AppCompatActivity {

    private TextView rfidTitle;
    private TextView scannedDate;
    private TextView areaName;
    private TextView countTotal, countFound, countNotFound, countInvalid;
    private RecyclerView itemsRecyclerView;
    private ImageView backButton;
    private EditText searchBar;
    private TextView noDataText;
    private ReportDetailsAdapter adapter;
    private List<ReportDetailResponse> detailList;
    private List<ReportDetailResponse> filteredList;
    private ApiService apiService;
    private ImageView expandIcon;
    private LinearLayout statsContainer;
    private boolean isExpanded = true;

    private String currentFilter = "total"; // Options: "total", "found", "notfound", "invalid"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rfid_details);

        initViews();
        setupApiService();
        setupRecyclerView();
        setupSearchFunctionality();

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        // Initialize with empty state
        showEmptyState();

        // Get data from intent with null checks
        Intent intent = getIntent();
        if (intent != null) {
            String rfidTag = intent.getStringExtra("rfid_tag");
            String date = intent.getStringExtra("scanned_date");
            String area = intent.getStringExtra("area_name");
            int totalCount = intent.getIntExtra("total_count", 0);
            String actionValue = intent.getStringExtra("action_value");

            // Set data to views with null checks
            if (rfidTitle != null && rfidTag != null) {
                rfidTitle.setText(rfidTag);
            }

            if (scannedDate != null && date != null) {
                scannedDate.setText(date);
            }

            if (areaName != null && area != null) {
                areaName.setText("Area: " + area);
            }

            // Set initial count values
            if (countTotal != null) countTotal.setText(String.valueOf(totalCount));
            if (countFound != null) countFound.setText("0");
            if (countNotFound != null) countNotFound.setText("0");
            if (countInvalid != null) countInvalid.setText("0");

            // Fetch detailed data using the action value
            if (actionValue != null && !actionValue.isEmpty()) {
                fetchReportDetails(actionValue);
            } else {
                // If no action value, show empty state
                showEmptyState();
            }

            if (expandIcon != null) {
                expandIcon.setOnClickListener(v -> toggleStats());
            }
        } else {
            // If no intent, show empty state
            showEmptyState();
        }
    }

    private void initViews() {
        backButton = findViewById(R.id.back_button);
        rfidTitle = findViewById(R.id.rfid_title);
        scannedDate = findViewById(R.id.scanned_date);
        areaName = findViewById(R.id.area_name);
        searchBar = findViewById(R.id.search_bar);
        noDataText = findViewById(R.id.no_data_text);
        countTotal = findViewById(R.id.count);
        countFound = findViewById(R.id.found);
        countNotFound = findViewById(R.id.notfound);
        countInvalid = findViewById(R.id.invalid);
        itemsRecyclerView = findViewById(R.id.items_recycler_view);
        expandIcon = findViewById(R.id.expand_icon);
        statsContainer = findViewById(R.id.stats_container);
        findViewById(R.id.total_card).setOnClickListener(v -> applyFilter("total"));
        findViewById(R.id.found_card).setOnClickListener(v -> applyFilter("found"));
        findViewById(R.id.notfound_card).setOnClickListener(v -> applyFilter("notfound"));
        findViewById(R.id.invalid_card).setOnClickListener(v -> applyFilter("invalid"));
    }
    private void applyFilter(String filterType) {
        currentFilter = filterType;
        // Optional: Clear search bar to avoid confusion
        if (searchBar != null) {
            searchBar.setText("");
        }
        filterData(""); // Re-filter with empty search but new status filter
    }
    private void showEmptyState() {
        if (noDataText != null) {
            noDataText.setVisibility(View.VISIBLE);
        }
        if (itemsRecyclerView != null) {
            itemsRecyclerView.setVisibility(View.GONE);
        }

        // Clear any existing data
        if (detailList != null) {
            detailList.clear();
        }
        if (filteredList != null) {
            filteredList.clear();
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        // Reset counts to 0
        updateCounts(0, 0, 0, 0);
    }

    private void showDataState() {
        if (noDataText != null) {
            noDataText.setVisibility(View.GONE);
        }
        if (itemsRecyclerView != null) {
            itemsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void updateCounts(int total, int found, int notFound, int invalid) {
        if (countTotal != null) countTotal.setText(String.valueOf(total));
        if (countFound != null) countFound.setText(String.valueOf(found));
        if (countNotFound != null) countNotFound.setText(String.valueOf(notFound));
        if (countInvalid != null) countInvalid.setText(String.valueOf(invalid));
    }

    private void toggleStats() {
        if (isExpanded) {
            rotateIcon(expandIcon, 180);
            collapse(statsContainer);
        } else {
            rotateIcon(expandIcon, 0);
            expand(statsContainer);
        }
        isExpanded = !isExpanded;
    }

    private void setupApiService() {
        retrofit2.Retrofit retrofit = AssetMobileRetrofitClient.getRetrofitInstance(Allvalues.Token);
        apiService = retrofit.create(ApiService.class);
    }

    private void rotateIcon(ImageView imageView, float toDegrees) {
        imageView.animate()
                .rotation(toDegrees)
                .setDuration(300)
                .start();
    }

    private void collapse(View view) {
        view.animate()
                .translationY(-view.getHeight())
                .alpha(0.0f)
                .setDuration(300)
                .withEndAction(() -> view.setVisibility(View.GONE))
                .start();
    }

    private void expand(View view) {
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0.0f);
        view.setTranslationY(-view.getHeight());

        view.animate()
                .translationY(0)
                .alpha(1.0f)
                .setDuration(300)
                .start();
    }

    private void setupRecyclerView() {
        detailList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new ReportDetailsAdapter(this, filteredList);
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemsRecyclerView.setAdapter(adapter);
    }

    private void setupSearchFunctionality() {
        if (searchBar != null) {
            searchBar.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterData(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
    }

    private void filterData(String searchText) {
        if (detailList == null || adapter == null) return;

        filteredList.clear();
        String lowerCaseQuery = searchText.toLowerCase().trim();

        for (ReportDetailResponse item : detailList) {
            boolean matchesSearch = true;
            if (!searchText.isEmpty()) {
                matchesSearch = (item.getAssetName() != null && item.getAssetName().toLowerCase().contains(lowerCaseQuery)) ||
                        (item.getCategoryName() != null && item.getCategoryName().toLowerCase().contains(lowerCaseQuery)) ||
                        (item.getSubCategoryName() != null && item.getSubCategoryName().toLowerCase().contains(lowerCaseQuery)) ||
                        (item.getFloorName() != null && item.getFloorName().toLowerCase().contains(lowerCaseQuery)) ||
                        (item.getRoomName() != null && item.getRoomName().toLowerCase().contains(lowerCaseQuery)) ||
                        (item.getTagStatus() != null && item.getTagStatus().toLowerCase().contains(lowerCaseQuery));
            }

            if (!matchesSearch) continue;

            // Apply status filter
            boolean matchesStatus = true;
            if (!currentFilter.equals("total") && item.getTagStatus() != null) {
                String status = item.getTagStatus().toLowerCase();
                switch (currentFilter) {
                    case "found":
                        matchesStatus = status.equals("found");
                        break;
                    case "notfound":
                        matchesStatus = status.equals("not found");
                        break;
                    case "invalid":
                        matchesStatus = status.equals("invalid");
                        break;
                }
            }

            if (matchesStatus) {
                filteredList.add(item);
            }
        }

        adapter.notifyDataSetChanged();

        // Update visibility
        if (filteredList.isEmpty()) {
            noDataText.setVisibility(View.VISIBLE);
            itemsRecyclerView.setVisibility(View.GONE);
        } else {
            noDataText.setVisibility(View.GONE);
            itemsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void calculateAndSetAllCounts() {
        if (detailList == null) {
            updateCounts(0, 0, 0, 0);
            return;
        }

        int foundCount = 0;
        int notFoundCount = 0;
        int invalidCount = 0;

        for (ReportDetailResponse detail : detailList) { // Iterate over the full list
            if (detail.getTagStatus() != null) {
                switch (detail.getTagStatus().toLowerCase()) {
                    case "found":
                        foundCount++;
                        break;
                    case "not found": notFoundCount++; break;
                    case "invalid": invalidCount++; break;
                }
            }
        }

        int totalCount = filteredList.size();
        updateCounts(totalCount, foundCount, notFoundCount, invalidCount);
    }

    private void fetchReportDetails(String reportKeyId) {
        Call<List<ReportDetailResponse>> call = apiService.getReportDetails(
                "", // startDate
                "", // endDate
                reportKeyId
        );

        // Log the request URL and body
        Log.d("RfidDetails", "Request URL: " + call.request().url());
        Log.d("RfidDetails", "Request Body: startDate='', endDate='', reportKeyId='" + reportKeyId + "'");

        call.enqueue(new Callback<List<ReportDetailResponse>>() {
            @Override
            public void onResponse(Call<List<ReportDetailResponse>> call, Response<List<ReportDetailResponse>> response) {
                // Log the raw response
                Log.d("RfidDetails", "Response Code: " + response.code());
                Log.d("RfidDetails", "Response Message: " + response.message());

                if (response.isSuccessful() && response.body() != null) {
                    Log.d("RfidDetails", "Response Body: " + response.body().toString());
                    List<ReportDetailResponse> details = response.body();
                    updateUIWithDetails(details);
                } else {
                    String errorBody = response.errorBody() != null ? response.errorBody().toString() : "null";
                    Log.e("RfidDetails", "API call failed: " + response.message() + ", Error Body: " + errorBody);
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<List<ReportDetailResponse>> call, Throwable t) {
                Log.e("RfidDetails", "API call failed on network level", t);
                Log.e("RfidDetails", "Network error: " + t.getMessage());
                showEmptyState();
            }
        });
    }

    private void updateUIWithDetails(List<ReportDetailResponse> details) {
        if (details == null || details.isEmpty()) {
            showEmptyState();
            return;
        }

        detailList.clear();
        detailList.addAll(details);

        filteredList.clear();
        filteredList.addAll(details);

        calculateAndSetAllCounts(); // This will set the top card counts correctly from the full list
        adapter.notifyDataSetChanged();
        showDataState();
    }
}