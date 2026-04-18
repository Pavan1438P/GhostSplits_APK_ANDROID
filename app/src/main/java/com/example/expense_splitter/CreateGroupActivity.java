package com.example.expense_splitter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class CreateGroupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        EditText etMembers = findViewById(R.id.etMembers);
        Button btnNext = findViewById(R.id.btnNext);

        btnNext.setOnClickListener(v -> {

            String countStr = etMembers.getText().toString();

            if (countStr.isEmpty()) {
                Toast.makeText(this, "Enter number of members", Toast.LENGTH_SHORT).show();
                return;
            }

            int count = Integer.parseInt(countStr);

            if (count <= 1) {
                Toast.makeText(this, "Members must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(this, MemberNamesActivity.class);
            i.putExtra("count", count);
            startActivity(i);
        });
    }
}