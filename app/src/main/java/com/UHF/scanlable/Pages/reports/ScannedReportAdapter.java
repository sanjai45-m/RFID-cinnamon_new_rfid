package com.UHF.scanlable.Pages.reports;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.api.reports.ScannedReportModel;
import com.UHF.scanlable.api.reports.details_page.RfidDetailsActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScannedReportAdapter extends RecyclerView.Adapter<ScannedReportAdapter.ViewHolder> {

    private List<ScannedReportModel> reportList;
    private Context context;
    private Set<Integer> selectedReportIds = new HashSet<>(); // Store Integer IDs
    private boolean selectionMode = false;
    private OnSelectionChangeListener selectionChangeListener;

    public interface OnSelectionChangeListener {
        void onSelectionChanged(int selectedCount);
        void onSelectionModeChanged(boolean isSelectionMode);
    }

    public ScannedReportAdapter(Context context, List<ScannedReportModel> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    public void setOnSelectionChangeListener(OnSelectionChangeListener listener) {
        this.selectionChangeListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scanned_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScannedReportModel report = reportList.get(position);

        holder.tvRfid.setText(report.getRfid());
        holder.tvDate.setText(report.getDate());
        holder.tvArea.setText("Area: " + report.getArea());
        holder.tvCount.setText(String.valueOf(report.getCount()));

        // Show/hide checkbox based on selection mode
        holder.checkBox.setVisibility(selectionMode ? View.VISIBLE : View.GONE);

        // Check selection using reportId - FIXED
        boolean isSelected = report.getReportId() != null &&
                selectedReportIds.contains(report.getReportId());
        holder.checkBox.setChecked(isSelected);

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                // Toggle selection using reportId - FIXED
                if (report.getReportId() != null) {
                    toggleSelection(report.getReportId());
                    holder.checkBox.setChecked(selectedReportIds.contains(report.getReportId()));
                    notifySelectionChanged();
                }
            } else {
                // Normal click - navigate to details
                navigateToDetails(report);
            }
        });

        // Long press listener to enter selection mode
        holder.itemView.setOnLongClickListener(v -> {
            if (!selectionMode) {
                setSelectionMode(true);
                if (report.getReportId() != null) {
                    toggleSelection(report.getReportId());
                    notifySelectionChanged();
                }
                return true; // Consume the event
            }
            return false;
        });

        // Checkbox click listener
        holder.checkBox.setOnClickListener(v -> {
            if (report.getReportId() != null) {
                toggleSelection(report.getReportId());
                notifySelectionChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    private void toggleSelection(Integer reportId) {
        if (selectedReportIds.contains(reportId)) {
            selectedReportIds.remove(reportId);
            Log.d("ScannedReportAdapter", "Removed selection: " + reportId);
        } else {
            selectedReportIds.add(reportId);
            Log.d("ScannedReportAdapter", "Added selection: " + reportId);
        }
        Log.d("ScannedReportAdapter", "Current selected IDs: " + selectedReportIds);
    }

    private void notifySelectionChanged() {
        if (selectionChangeListener != null) {
            selectionChangeListener.onSelectionChanged(selectedReportIds.size());
            Log.d("ScannedReportAdapter", "Notified selection change: " + selectedReportIds.size() + " items");
        }
    }

    public void setSelectionMode(boolean enabled) {
        this.selectionMode = enabled;
        if (!enabled) {
            selectedReportIds.clear();
            Log.d("ScannedReportAdapter", "Selection mode disabled, cleared selections");
        }
        if (selectionChangeListener != null) {
            selectionChangeListener.onSelectionModeChanged(enabled);
        }
        notifyDataSetChanged();
        Log.d("ScannedReportAdapter", "Selection mode: " + enabled);
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    public List<Integer> getSelectedReportIds() {
        // Return the actual selected report IDs as List<Integer> - FIXED
        List<Integer> selectedIds = new ArrayList<>(selectedReportIds);
        Log.d("ScannedReportAdapter", "Returning selected IDs: " + selectedIds);
        return selectedIds;
    }

    public void clearSelection() {
        selectedReportIds.clear();
        notifySelectionChanged();
        notifyDataSetChanged();
    }

    private void navigateToDetails(ScannedReportModel report) {
        Intent intent = new Intent(context, RfidDetailsActivity.class);
        intent.putExtra("rfid_tag", report.getRfid());
        intent.putExtra("scanned_date", report.getDate());
        intent.putExtra("area_name", report.getArea());
        intent.putExtra("total_count", report.getCount());
        intent.putExtra("action_value", report.getAction());
        context.startActivity(intent);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRfid, tvDate, tvArea, tvCount;
        ImageView iconReport;
        CheckBox checkBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconReport = itemView.findViewById(R.id.icon_report);
            tvRfid = itemView.findViewById(R.id.tv_rfid);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvArea = itemView.findViewById(R.id.tv_area);
            tvCount = itemView.findViewById(R.id.tv_count);
            checkBox = itemView.findViewById(R.id.checkbox_select);
        }
    }
}