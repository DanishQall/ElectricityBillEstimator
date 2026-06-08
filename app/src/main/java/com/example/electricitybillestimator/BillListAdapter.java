package com.example.electricitybillestimator;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;

public class BillListAdapter extends ArrayAdapter<BillRecord> {

    private final Context        context;
    private final List<BillRecord> items;

    // ── Constructor ───────────────────────────────────────────────────────────
    public BillListAdapter(Context context, List<BillRecord> items) {
        super(context, R.layout.list_item_bill, items);
        this.context = context;
        this.items   = items;
    }

    // ── ViewHolder – caches view references for faster scrolling ──────────────
    static class ViewHolder {
        TextView tvIndex;
        TextView tvMonth;
        TextView tvFinalCost;
    }

    // ── getView – called for each row in the list ─────────────────────────────
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            // Inflate the custom row layout
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.list_item_bill, parent, false);

            // Create and tag the holder
            holder             = new ViewHolder();
            holder.tvIndex     = convertView.findViewById(R.id.tvItemIndex);
            holder.tvMonth     = convertView.findViewById(R.id.tvItemMonth);
            holder.tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);
            convertView.setTag(holder);
        } else {
            // Re-use the cached holder
            holder = (ViewHolder) convertView.getTag();
        }

        // ── Populate the row with data ─────────────────────────────────────
        BillRecord record = items.get(position);

        // Row number (1-based, reversed so newest is #1)
        holder.tvIndex.setText(String.valueOf(position + 1));

        // Month name
        holder.tvMonth.setText(record.getMonth());

        // Final cost formatted to 2 decimal places
        holder.tvFinalCost.setText(
                String.format(Locale.getDefault(), "RM %.2f", record.getFinalCost())
        );

        return convertView;
    }
}
