package com.example.fitnessworkoutrepstracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvStats = findViewById(R.id.tvDetailStats);
        Button btnBack = findViewById(R.id.btnBack);

        // Ambil data daripada Intent
        String name = getIntent().getStringExtra("EX_NAME");
        int sets = getIntent().getIntExtra("SETS", 0);
        int reps = getIntent().getIntExtra("REPS", 0);

        // Set pada TextView
        tvName.setText(name);
        tvStats.setText(sets + " Sets x " + reps + " Reps");

        btnBack.setOnClickListener(v -> finish()); // Tutup skrin dan kembali
    }
}