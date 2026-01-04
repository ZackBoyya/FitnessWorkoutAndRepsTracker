package com.example.fitnessworkoutrepstracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter; // Tambah ini
import android.widget.AutoCompleteTextView; // Tambah ini
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout; // Tambah ini
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText etSets, etReps, etDuration;
    private Button btnSave;
    private RecyclerView recyclerView;
    private WorkoutDatabase db;
    private WorkoutAdapter adapter;
    private TextView tvWeeklySummary;
    private MaterialCardView cardWeekly;

    // Tambahan untuk Dropdown
    private AutoCompleteTextView autoCompleteExercise;
    private TextInputLayout layoutOtherExercise;
    private EditText etOtherExercise;
    private String selectedExercise = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inisialisasi View
        tvWeeklySummary = findViewById(R.id.tvWeeklySummary);
        cardWeekly = findViewById(R.id.cardWeekly);
        etSets = findViewById(R.id.etSets);
        etReps = findViewById(R.id.etReps);
        etDuration = findViewById(R.id.etDuration);
        btnSave = findViewById(R.id.btnSave);
        recyclerView = findViewById(R.id.recyclerView);

        // Inisialisasi untuk Dropdown
        autoCompleteExercise = findViewById(R.id.autoCompleteExercise);
        layoutOtherExercise = findViewById(R.id.layoutOtherExercise);
        etOtherExercise = findViewById(R.id.etOtherExercise);

        // 2. Setup Dropdown List
        String[] exerciseItems = {
                "Push Up", "Sit Up", "Squat", "Plank", "Lunge",
                "Burpees", "Bench Press", "Deadlift", "Pull Up", "Dips",
                "Bicep Curl", "Tricep Extension", "Shoulder Press", "Leg Press", "Lain-lain"
        };

        ArrayAdapter<String> adapterItems = new ArrayAdapter<>(this, R.layout.list_item, exerciseItems);
        autoCompleteExercise.setAdapter(adapterItems);

        // Logik apabila item dropdown dipilih
        autoCompleteExercise.setOnItemClickListener((parent, view, position, id) -> {
            selectedExercise = parent.getItemAtPosition(position).toString();
            if (selectedExercise.equals("Lain-lain")) {
                layoutOtherExercise.setVisibility(View.VISIBLE);
                etOtherExercise.requestFocus();
            } else {
                layoutOtherExercise.setVisibility(View.GONE);
                etOtherExercise.setText("");
            }
        });

        // 3. Inisialisasi Database
        db = WorkoutDatabase.getInstance(this);

        // 4. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkoutAdapter();
        recyclerView.setAdapter(adapter);

        db.workoutDao().getAllWorkouts().observe(this, workouts -> {
            if (workouts != null) {
                adapter.setWorkoutList(workouts);
            }
        });

        // 5. Logik Butang Simpan
        btnSave.setOnClickListener(v -> {
            String finalName;
            // Tentukan nama senaman berdasarkan dropdown
            if (selectedExercise.equals("Lain-lain")) {
                finalName = etOtherExercise.getText().toString().trim();
            } else {
                finalName = selectedExercise;
            }

            String sSets = etSets.getText().toString().trim();
            String sReps = etReps.getText().toString().trim();
            String sDuration = etDuration.getText().toString().trim();

            if (finalName.isEmpty() || sSets.isEmpty() || sReps.isEmpty() || sDuration.isEmpty()) {
                Toast.makeText(this, "Sila isi semua ruangan", Toast.LENGTH_SHORT).show();
            } else {
                saveWorkout(finalName, Integer.parseInt(sSets), Integer.parseInt(sReps), Integer.parseInt(sDuration));
                clearFields();
            }
        });

        // 6. Navigasi ke Sejarah
        cardWeekly.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        updateWeeklySummary();
    }

    private void saveWorkout(String name, int sets, int reps, int duration) {
        long currentTime = Calendar.getInstance().getTimeInMillis();
        Workout newWorkout = new Workout(name, sets, reps, duration, currentTime);

        new Thread(() -> {
            db.workoutDao().insert(newWorkout);
            updateWeeklySummary();
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Rekod berjaya disimpan!", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private void clearFields() {
        autoCompleteExercise.setText("", false);
        etOtherExercise.setText("");
        layoutOtherExercise.setVisibility(View.GONE);
        etSets.setText("");
        etReps.setText("");
        etDuration.setText("");
        selectedExercise = "";
        autoCompleteExercise.requestFocus();
    }

    private void updateWeeklySummary() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        long sevenDaysAgo = cal.getTimeInMillis();

        new Thread(() -> {
            int count = db.workoutDao().getWeeklyCount(sevenDaysAgo);
            runOnUiThread(() -> tvWeeklySummary.setText(count + " Senaman dilakukan"));
        }).start();
    }
}