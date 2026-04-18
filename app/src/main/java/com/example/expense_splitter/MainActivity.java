package com.example.expense_splitter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    List<Transaction> transactions = new ArrayList<>();

    boolean[] selectedItems;
    ArrayList<Integer> selectedIndexes = new ArrayList<>();
    ArrayList<String> selectedNames = new ArrayList<>();

    String groupId; // 🔥 ADDED

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get members
        ArrayList<String> members = getIntent().getStringArrayListExtra("members");

        // View
        Spinner spinnerMembers = findViewById(R.id.spinnerMembers);
        EditText etAmount = findViewById(R.id.etAmount);
        EditText etDesc = findViewById(R.id.etDesc);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSee = findViewById(R.id.btnSee);
        Button btnEnd = findViewById(R.id.btnEnd);
        Button btnSelectMembers = findViewById(R.id.btnSelectMembers);
        Button btnShare = findViewById(R.id.btnShare); // 🔥 ADDED

        TextView tvSelectedMembers = findViewById(R.id.tvSelectedMembers);

        // 🔥 Generate Group ID
        groupId = UUID.randomUUID().toString().substring(0, 8);

        // Spinner setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                members
        );

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerMembers.setAdapter(adapter);

        // Multi-select init
        selectedItems = new boolean[members.size()];

        // Multi-select dialog
        btnSelectMembers.setOnClickListener(v -> {

            String[] memberArray = members.toArray(new String[0]);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Members");

            builder.setMultiChoiceItems(memberArray, selectedItems,
                    (dialog, which, isChecked) -> {

                        if (isChecked) {
                            if (!selectedIndexes.contains(which)) {
                                selectedIndexes.add(which);
                            }
                        } else {
                            selectedIndexes.remove(Integer.valueOf(which));
                        }
                    });

            builder.setPositiveButton("OK", (dialog, which) -> {
                selectedNames.clear();

                for (int i : selectedIndexes) {
                    selectedNames.add(memberArray[i]);
                }

                tvSelectedMembers.setText(TextUtils.join(", ", selectedNames));
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });

        // 🔥 SHARE BUTTON LOGIC
        btnShare.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Share Permission")
                    .setMessage("Do you want others to EDIT or VIEW only?")
                    .setPositiveButton("Edit", (d, i) -> {
                        shareGroup("EDIT");
                    })
                    .setNegativeButton("View Only", (d, i) -> {
                        shareGroup("VIEW");
                    })
                    .show();
        });

        // Add Transaction
        btnAdd.setOnClickListener(v -> {

            String amtStr = etAmount.getText().toString();

            if (amtStr.isEmpty()) {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedNames.isEmpty()) {
                Toast.makeText(this, "Select members", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amtStr);

            String payer = spinnerMembers.getSelectedItem().toString();
            String onWhom = TextUtils.join(", ", selectedNames);
            String desc = etDesc.getText().toString();

            String date = new SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
            ).format(new Date());

            Transaction t = new Transaction(payer, amount, onWhom, desc, date);
            transactions.add(t);

            Toast.makeText(this, "Transaction Added", Toast.LENGTH_SHORT).show();

            // Clear form
            etAmount.setText("");
            etDesc.setText("");
            spinnerMembers.setSelection(0);

            selectedIndexes.clear();
            selectedNames.clear();
            Arrays.fill(selectedItems, false);
            tvSelectedMembers.setText("No members selected");
        });

        // See Transactions (NO SPLIT)
        btnSee.setOnClickListener(v -> {
            Intent i = new Intent(this, SummaryActivity.class);
            i.putExtra("data", new ArrayList<>(transactions));
            i.putExtra("showSplit", false);
            startActivity(i);
        });

        // End Journey (WITH SPLIT)
        btnEnd.setOnClickListener(v -> {
            Intent i = new Intent(this, SummaryActivity.class);
            i.putExtra("data", new ArrayList<>(transactions));
            i.putExtra("showSplit", true);
            startActivity(i);
        });
    }

    // 🔥 SHARE FUNCTION
    private void shareGroup(String type) {

        String link = "https://ghostsplits.app/group?id=" + groupId + "&mode=" + type;

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        intent.putExtra(Intent.EXTRA_SUBJECT, "Join My Expense Group");
        intent.putExtra(Intent.EXTRA_TEXT,
                "Join my GhostSplits group:\n" + link);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}