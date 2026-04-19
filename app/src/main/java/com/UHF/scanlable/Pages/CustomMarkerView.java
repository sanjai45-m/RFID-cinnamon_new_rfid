package com.UHF.scanlable.Pages;

import android.content.Context;
import android.widget.TextView;
import android.widget.LinearLayout;

import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;
import com.UHF.scanlable.R;

public class CustomMarkerView extends MarkerView {

    private TextView tvTotal, tvFound, tvNotFound, tvInvalid;

    public CustomMarkerView(Context context, int layoutResource) {
        super(context, layoutResource);

        tvTotal = findViewById(R.id.tv_total);
        tvFound = findViewById(R.id.tv_found);
        tvNotFound = findViewById(R.id.tv_not_found);
        tvInvalid = findViewById(R.id.tv_invalid);
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        if (e instanceof BarEntry) {
            BarEntry barEntry = (BarEntry) e;
            float[] stacks = barEntry.getYVals();

            if (stacks != null && stacks.length >= 3) {
                int found = (int) stacks[0];
                int notFound = (int) stacks[1];
                int invalid = (int) stacks[2];
                int total = found + notFound + invalid;

                tvTotal.setText("Total: " + total);
                tvFound.setText("Found: " + found);
                tvNotFound.setText("Not Found: " + notFound);
                tvInvalid.setText("Invalid: " + invalid);
            }
        }

        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        // Center the marker horizontally, and position above the bar
        return new MPPointF(-(getWidth() / 2), -getHeight());
    }
}