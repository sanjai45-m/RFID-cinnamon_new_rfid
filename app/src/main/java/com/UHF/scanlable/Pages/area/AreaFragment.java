package com.UHF.scanlable.Pages.area;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.Pages.floor.FloorListFragment;
import com.UHF.scanlable.Pages.scan.FragmentRR;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.area.AreaResponse;
import com.UHF.scanlable.api.auth.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AreaFragment extends Fragment {
    private ApiService apiService;

    private RecyclerView recyclerView;
    private AreaAdapter adapter;
    private List<AreaResponse.Area> areaList = new ArrayList<>();
    private List<AreaResponse.Area> filteredList = new ArrayList<>();
    private EditText searchEditText;
    private ImageButton clearSearchButton;
    private TextView noResultsText;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_area, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupRecyclerView();
        setupSearchFunctionality();
        fetchAreas();
        setupHideKeyboardOnOutsideTouch(view);

    }
    private void hideKeyboard() {
        if (searchEditText != null) {
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) requireContext()
                            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
            searchEditText.clearFocus();
        }
    }
    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        searchEditText = view.findViewById(R.id.searchEditText);
        clearSearchButton = view.findViewById(R.id.clearSearchButton);
        noResultsText = view.findViewById(R.id.noResultsText);

        // Hide no results text initially
        noResultsText.setVisibility(View.GONE);
    }
    private void setupHideKeyboardOnOutsideTouch(View view) {
        // Set touch listener on the root view
        view.setOnTouchListener((v, event) -> {
            // Check if the touch is outside the EditText
            if (searchEditText != null && !searchEditText.isFocused()) {
                return false;
            }

            // Hide keyboard
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) requireContext()
                            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);

            // Clear focus from EditText
            searchEditText.clearFocus();

            return false;
        });
    }
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AreaAdapter(filteredList, this::onAreaClicked);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearchFunctionality() {
        // Search text watcher
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAreas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear search button
        clearSearchButton.setOnClickListener(v -> {
            searchEditText.setText("");
            filterAreas("");
        });

        // Clear button visibility based on search text
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearSearchButton.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterAreas(String query) {
        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(areaList);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (AreaResponse.Area area : areaList) {
                if (area.getAreaName() != null &&
                        area.getAreaName().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(area);
                }
            }
        }

        updateUI();
    }

    private void updateUI() {
        adapter.updateList(filteredList);

        // Show/hide no results message
        if (filteredList.isEmpty() && !areaList.isEmpty()) {
            noResultsText.setVisibility(View.VISIBLE);
            noResultsText.setText("No areas found for your search");
        } else if (areaList.isEmpty()) {
            noResultsText.setVisibility(View.VISIBLE);
            noResultsText.setText("No areas available");
        } else {
            noResultsText.setVisibility(View.GONE);
        }
    }@Override
    public void onPause() {
        super.onPause();
        hideKeyboard();
    }

    private void onAreaClicked(AreaResponse.Area area) {
        hideKeyboard();
        String areaName = area.getAreaName();
        if (areaName != null) {
            if (areaName.toLowerCase().contains("floor")) {
                // Navigate to FloorListFragment
                FloorListFragment fragment = new FloorListFragment();
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            } else {
                // Navigate to FragmentRR with asset count
                int assetCount = area.getAssetCount();
                FragmentRR fragment = FragmentRR.newInstance(assetCount, areaName);

                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        }
    }

    private void fetchAreas() {
        apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
        Call<AreaResponse> call = apiService.getAreas();

        call.enqueue(new Callback<AreaResponse>() {
            @Override
            public void onResponse(@NonNull Call<AreaResponse> call, @NonNull Response<AreaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AreaResponse.Area> areas = response.body().getResponses();
                    if (areas != null) {
                        areaList.clear();
                        areaList.addAll(areas);
                        filterAreas(searchEditText.getText().toString());
                    }
                } else {
                    if (getContext() != null && isAdded()) {
                        Toast.makeText(requireContext(), "Your message", Toast.LENGTH_SHORT).show();
                    }
                    updateUI();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AreaResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                updateUI();
            }
        });
    }
}