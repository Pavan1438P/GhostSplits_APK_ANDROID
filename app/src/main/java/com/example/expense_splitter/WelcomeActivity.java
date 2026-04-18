package com.example.expense_splitter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button btnCreate = findViewById(R.id.btnCreateGroup);

        btnCreate.setOnClickListener(v -> {
            Intent i = new Intent(WelcomeActivity.this, CreateGroupActivity.class);
            startActivity(i);
        });
        TextView tvWebsite = findViewById(R.id.tvWebsite);

        tvWebsite.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse("https://ghostsplits.com"));
            startActivity(intent);
        });
    }
}