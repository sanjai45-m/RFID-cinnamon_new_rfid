package com.UHF.scanlable.api.reports;


import com.google.gson.annotations.SerializedName;

public class RfidReportData {
    @SerializedName("action")
    private String action;

    @SerializedName("createdDate")
    private String createdDate;

    @SerializedName("uniqueReportKey")
    private String uniqueReportKey;

    @SerializedName("areaName")
    private String areaName;

    @SerializedName("floorName")
    private String floorName;

    @SerializedName("roomName")
    private String roomName;

    @SerializedName("detailsCount")
    private String detailsCount;

    @SerializedName("foundCount")
    private String foundCount;

    @SerializedName("notFoundCount")
    private String notFoundCount;

    @SerializedName("invalidCount")
    private String invalidCount;

    // Getters and Setters
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public String getUniqueReportKey() { return uniqueReportKey; }
    public void setUniqueReportKey(String uniqueReportKey) { this.uniqueReportKey = uniqueReportKey; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getFloorName() { return floorName; }
    public void setFloorName(String floorName) { this.floorName = floorName; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getDetailsCount() { return detailsCount; }
    public void setDetailsCount(String detailsCount) { this.detailsCount = detailsCount; }

    public String getFoundCount() { return foundCount; }
    public void setFoundCount(String foundCount) { this.foundCount = foundCount; }

    public String getNotFoundCount() { return notFoundCount; }
    public void setNotFoundCount(String notFoundCount) { this.notFoundCount = notFoundCount; }

    public String getInvalidCount() { return invalidCount; }
    public void setInvalidCount(String invalidCount) { this.invalidCount = invalidCount; }
}