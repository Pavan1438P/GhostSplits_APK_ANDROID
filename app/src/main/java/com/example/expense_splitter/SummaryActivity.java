package com.example.expense_splitter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.*;

import java.util.*;

public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        TextView tvData = findViewById(R.id.tvData);
        TextView tvSplit = findViewById(R.id.tvSplit);
        TextView tvSplitHeading = findViewById(R.id.tvSplitHeading);
        Button btnDone = findViewById(R.id.btnDone);

        ArrayList<Transaction> data =
                (ArrayList<Transaction>) getIntent().getSerializableExtra("data");

        boolean showSplit = getIntent().getBooleanExtra("showSplit", false);

        StringBuilder details = new StringBuilder();

        Map<String, Double> paid = new HashMap<>();
        Map<String, Double> owe = new HashMap<>();

        for (Transaction t : data) {

            details.append(t.payer).append(" paid ₹").append(t.amount)
                    .append("\nFor: ").append(t.onWhom)
                    .append("\nDescription: ").append(t.description)
                    .append("\n").append(t.date)
                    .append("\n\n");

            paid.put(t.payer, paid.getOrDefault(t.payer, 0.0) + t.amount);

            String[] persons = t.onWhom.split(",");
            double share = t.amount / persons.length;

            for (String p : persons) {
                p = p.trim();
                owe.put(p, owe.getOrDefault(p, 0.0) + share);
            }
        }

        tvData.setText(details.toString());

        // 🔥 CONTROL VISIBILITY
        if (showSplit) {

            Map<String, Double> balance = new HashMap<>();
            Set<String> all = new HashSet<>();
            all.addAll(paid.keySet());
            all.addAll(owe.keySet());

            for (String p : all) {
                balance.put(p,
                        paid.getOrDefault(p, 0.0) - owe.getOrDefault(p, 0.0));
            }

            StringBuilder result = new StringBuilder();

            for (String d : balance.keySet()) {
                if (balance.get(d) < 0) {
                    double debt = -balance.get(d);

                    for (String c : balance.keySet()) {
                        if (balance.get(c) > 0) {

                            double pay = Math.min(debt, balance.get(c));

                            result.append(d).append(" pays ₹")
                                    .append(String.format("%.2f", pay))
                                    .append(" to ").append(c).append("\n");

                            balance.put(d, balance.get(d) + pay);
                            balance.put(c, balance.get(c) - pay);

                            debt -= pay;
                            if (debt <= 0) break;
                        }
                    }
                }
            }

            tvSplit.setText(result.toString());

        } else {
            // ❌ HIDE EVERYTHING RELATED TO SPLIT
            tvSplit.setVisibility(View.GONE);
            tvSplitHeading.setVisibility(View.GONE);
            btnDone.setVisibility(View.GONE);
        }

        btnDone.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Important")
                    .setMessage("All data will be deleted permanently. Continue?")
                    .setPositiveButton("Yes, Done", (d, i) -> {
                        startActivity(new Intent(this, WelcomeActivity.class));
                    })
                    .setNegativeButton("No, Continue", (d, i) -> {
                        finish(); // back to MainActivity
                    })
                    .show();
        });
        TextView tvWebsite = findViewById(R.id.tvWebsite);

        tvWebsite.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse("https://ghostsplits.com"));
            startActivity(intent);
        });
    }
}