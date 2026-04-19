package com.UHF.scanlable.api.reports;

import java.util.List;

public class SendReportRequest {
    private int Draw = 1;
    private int Start = 1;
    private int Length = -1;
    private String SearchValue = "";
    private String OrderColumn = "createdDate";
    private String OrderDir = "desc";
    private String AreaId = "0";
    private String BranchId = "0";
    private String RoomId = "0";
    private String FloorId = "0";
    private String StartDate = "";
    private String EndDate = "";
    private List<String> EmailId;
    private List<String> Whatsapp;
    private List<Integer> SelectedReportIds; // Make sure this field exists

    // Updated constructor - make sure SelectedReportIds is set here
    public SendReportRequest(List<String> emailId, List<String> whatsapp,
                             String areaId, String floorId, String roomId,
                             String startDate, String endDate,
                             List<Integer> selectedReportIds) {
        this.EmailId = emailId != null ? emailId : java.util.Collections.emptyList();
        this.Whatsapp = whatsapp != null ? whatsapp : java.util.Collections.emptyList();
        this.AreaId = areaId != null ? areaId : "0";
        this.FloorId = floorId != null ? floorId : "0";
        this.RoomId = roomId != null ? roomId : "0";
        this.StartDate = startDate != null ? startDate : "";
        this.EndDate = endDate != null ? endDate : "";
        this.SelectedReportIds = selectedReportIds != null ? selectedReportIds : java.util.Collections.emptyList(); // ✅ Set it here
    }

    // Getters
    public int getDraw() { return Draw; }
    public int getStart() { return Start; }
    public int getLength() { return Length; }
    public String getSearchValue() { return SearchValue; }
    public String getOrderColumn() { return OrderColumn; }
    public String getOrderDir() { return OrderDir; }
    public String getAreaId() { return AreaId; }
    public String getBranchId() { return BranchId; }
    public String getRoomId() { return RoomId; }
    public String getFloorId() { return FloorId; }
    public String getStartDate() { return StartDate; }
    public String getEndDate() { return EndDate; }
    public List<String> getEmailId() { return EmailId; }
    public List<String> getWhatsapp() { return Whatsapp; }
    public List<Integer> getSelectedReportIds() { return SelectedReportIds; }

    // Setter (remove this if you're using constructor only)
    public void setSelectedReportIds(List<Integer> selectedReportIds) {
        this.SelectedReportIds = selectedReportIds != null ? selectedReportIds : java.util.Collections.emptyList();
    }
}