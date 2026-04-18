package com.example.expense_splitter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.*;

public class MemberNamesActivity extends AppCompatActivity {

    List<EditText> inputs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_names);

        LinearLayout container = findViewById(R.id.memberContainer);
        Button btnCreate = findViewById(R.id.btnCreate);

        int count = getIntent().getIntExtra("count", 0);

        // Generate input fields
        for (int i = 1; i <= count; i++) {
            EditText et = new EditText(this);
            et.setHint("Member " + i);

// HEX COLORS
            et.setTextColor(android.graphics.Color.parseColor("#FAF3DD"));

// Padding
            et.setPadding(20, 20, 20, 20);

// ADD TO UI + LIST
            container.addView(et);
            inputs.add(et);
        }

        btnCreate.setOnClickListener(v -> {

            ArrayList<String> names = new ArrayList<>();

            for (EditText et : inputs) {
                String name = et.getText().toString().trim();

                if (name.isEmpty()) {
                    Toast.makeText(this, "Enter all names", Toast.LENGTH_SHORT).show();
                    return;
                }

                names.add(name);
            }

            if (new HashSet<>(names).size() != names.size()) {
                Toast.makeText(this, "Duplicate names not allowed", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(this, MainActivity.class);
            i.putStringArrayListExtra("members", names);
            startActivity(i);
        });
    }
}