package com.UHF.scanlable.api.reports;

import android.util.Log;

public class ScannedReportModel {
    private String rfid; // uniqueReportKey (String)
    private Integer reportId; // This should be the ACTION ID
    private String date;
    private String area;
    private int count;
    private String action; // This contains the actual report ID
    private boolean selected = false;

    public ScannedReportModel(String rfid, String date, String area, int count) {
        this.rfid = rfid;
        this.date = date;
        this.area = area;
        this.count = count;
    }

    // Add constructor with action
    public ScannedReportModel(String uniqueReportKey, String date, String area, int count, String action) {
        this.rfid = uniqueReportKey;
        this.date = date;
        this.area = area;
        this.count = count;
        this.action = action;

        // Parse the ACTION field to get the report ID
        parseActionToReportId(action);
    }

    private void parseActionToReportId(String action) {
        Log.d("ScannedReportModel", "Parsing action: '" + action + "'");

        if (action == null || action.isEmpty()) {
            this.reportId = null;
            Log.w("ScannedReportModel", "Action is null or empty");
            return;
        }

        try {
            // Try different parsing strategies

            // 1. If action is directly a number like "2089"
            if (action.matches("\\d+")) {
                this.reportId = Integer.parseInt(action);
                Log.d("ScannedReportModel", "✅ Direct number parsed: " + this.reportId);
                return;
            }

            // 2. If action contains numbers, extract the first numeric sequence
            String numericPart = action.replaceAll("[^0-9]", "");
            if (!numericPart.isEmpty()) {
                this.reportId = Integer.parseInt(numericPart);
                Log.d("ScannedReportModel", "✅ Extracted number from action: " + this.reportId + " from '" + action + "'");
                return;
            }

            // 3. If no numbers found
            this.reportId = null;
            Log.w("ScannedReportModel", "❌ No numeric ID found in action: '" + action + "'");

        } catch (NumberFormatException e) {
            this.reportId = null;
            Log.e("ScannedReportModel", "❌ Failed to parse reportId from action: '" + action + "'", e);
        }
    }

    // Getters and Setters
    public String getRfid() { return rfid; }
    public Integer getReportId() { return reportId; }
    public void setRfid(String rfid) { this.rfid = rfid; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getAction() { return action; }
    public void setAction(String action) {
        this.action = action;
        parseActionToReportId(action); // Re-parse when action is set
    }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}