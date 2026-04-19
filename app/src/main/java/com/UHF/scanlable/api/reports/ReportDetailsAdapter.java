package com.UHF.scanlable.api.reports;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.api.reports.details_page.ReportDetailResponse;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportDetailsAdapter extends RecyclerView.Adapter<ReportDetailsAdapter.ViewHolder> {

    private Context context;
    private List<ReportDetailResponse> detailList;

    public ReportDetailsAdapter(Context context, List<ReportDetailResponse> detailList) {
        this.context = context;
        this.detailList = detailList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_detail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReportDetailResponse detail = detailList.get(position);

        // Set asset name
        holder.itemName.setText(detail.getAssetName() != null ? detail.getAssetName() : "Unknown Asset");

        // Set status with appropriate background
        String status = detail.getTagStatus();
        holder.itemStatus.setText(status != null ? status : "Unknown");

        if (status != null) {
            switch (status.toLowerCase()) {
                case "found":
                    holder.itemStatus.setBackgroundResource(R.drawable.status_found_bg);
                    holder.itemStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                    break;
                case "not found":
                    holder.itemStatus.setBackgroundResource(R.drawable.status_not_found_bg);
                    holder.itemStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                    break;
                case "invalid":
                    holder.itemStatus.setBackgroundResource(R.drawable.status_invalid_bg);
                    holder.itemStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                    break;
                default:
                    // Handle unknown status
                    holder.itemStatus.setBackgroundResource(R.drawable.status_found_bg);
                    holder.itemStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                    break;
            }
        }

        // Format and set created date
        String formattedDate = formatDateForDisplay(detail.getCreatedDate());
        holder.itemCreatedDate.setText("Created Date : " + formattedDate);

        // Set category and subcategory in separate fields
        holder.itemCategory.setText(detail.getCategoryName() != null ? detail.getCategoryName() : "N/A");
        holder.itemSubcategory.setText(detail.getSubCategoryName() != null ? detail.getSubCategoryName() : "N/A");

        // Set floor and room in separate fields
        holder.itemFloor.setText(detail.getFloorName() != null ? detail.getFloorName() : "N/A");
        holder.itemRoom.setText(detail.getRoomName() != null ? detail.getRoomName() : "N/A");
    }

    private String formatDateForDisplay(String apiDate) {
        if (apiDate == null || apiDate.isEmpty()) {
            return "N/A";
        }

        try {
            // Input format: "2025-09-17"
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

            Date date = inputFormat.parse(apiDate);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return apiDate; // Return original if parsing fails
        }
    }

    @Override
    public int getItemCount() {
        return detailList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemStatus, itemCreatedDate, itemCategory, itemSubcategory, itemFloor, itemRoom;
        ImageView itemImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.item_image);
            itemName = itemView.findViewById(R.id.item_name);
            itemStatus = itemView.findViewById(R.id.item_status);
            itemCreatedDate = itemView.findViewById(R.id.item_created_date);
            itemCategory = itemView.findViewById(R.id.item_category);
            itemSubcategory = itemView.findViewById(R.id.item_subcategory);
            itemFloor = itemView.findViewById(R.id.item_floor);
            itemRoom = itemView.findViewById(R.id.item_room);
        }
    }

    // Update data method
    public void updateData(List<ReportDetailResponse> newDetailList) {
        this.detailList = newDetailList;
        notifyDataSetChanged();
    }
}