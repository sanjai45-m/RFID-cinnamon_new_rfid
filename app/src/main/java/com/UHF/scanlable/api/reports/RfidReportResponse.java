package com.UHF.scanlable.api.reports;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RfidReportResponse {
    @SerializedName("draw")
    private int draw;

    @SerializedName("recordsTotal")
    private int recordsTotal;

    @SerializedName("recordsFiltered")
    private int recordsFiltered;

    @SerializedName("data")
    private List<RfidReportData> data;

    // Getters and Setters
    public int getDraw() { return draw; }
    public void setDraw(int draw) { this.draw = draw; }

    public int getRecordsTotal() { return recordsTotal; }
    public void setRecordsTotal(int recordsTotal) { this.recordsTotal = recordsTotal; }

    public int getRecordsFiltered() { return recordsFiltered; }
    public void setRecordsFiltered(int recordsFiltered) { this.recordsFiltered = recordsFiltered; }

    public List<RfidReportData> getData() { return data; }
    public void setData(List<RfidReportData> data) { this.data = data; }
}