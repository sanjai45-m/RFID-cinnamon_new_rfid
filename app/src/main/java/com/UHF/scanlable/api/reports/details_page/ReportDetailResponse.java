package com.UHF.scanlable.api.reports.details_page;

import com.google.gson.annotations.SerializedName;

public class ReportDetailResponse {
    @SerializedName("createdDate")
    private String createdDate;

    @SerializedName("assetName")
    private String assetName;

    @SerializedName("areaName")
    private String areaName;

    @SerializedName("floorName")
    private String floorName;

    @SerializedName("roomName")
    private String roomName;

    @SerializedName("categoryName")
    private String categoryName;

    @SerializedName("subCategoryName")
    private String subCategoryName;

    @SerializedName("tagStatus")
    private String tagStatus;

    // Getters and Setters
    public String getCreatedDate() { return (createdDate == null || createdDate.isEmpty()) ? "N/A" : createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public String getAssetName() { return (assetName == null || assetName.isEmpty()) ? "N/A" : assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getAreaName() { return (areaName == null || areaName.isEmpty()) ? "N/A" : areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getFloorName() { return (floorName == null || floorName.isEmpty()) ? "N/A" : floorName; }
    public void setFloorName(String floorName) { this.floorName = floorName; }

    public String getRoomName() { return (roomName == null || roomName.isEmpty()) ? "N/A" : roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getCategoryName() { return (categoryName == null || categoryName.isEmpty()) ? "N/A" : categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSubCategoryName() { return (subCategoryName == null || subCategoryName.isEmpty()) ? "N/A" : subCategoryName; }
    public void setSubCategoryName(String subCategoryName) { this.subCategoryName = subCategoryName; }

    public String getTagStatus() { return (tagStatus == null || tagStatus.isEmpty()) ? "N/A" : tagStatus; }
    public void setTagStatus(String tagStatus) { this.tagStatus = tagStatus; }
}