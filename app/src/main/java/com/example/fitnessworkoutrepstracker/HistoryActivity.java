package com.example.fitnessworkoutrepstracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputLayout;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private WorkoutAdapter adapter;
    private WorkoutDatabase db;
    private android.widget.ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = WorkoutDatabase.getInstance(this);

        // 1. Inisialisasi Butang Back
        btnBack = findViewById(R.id.btnBackToMain);
        btnBack.setOnClickListener(v -> finish());

        // 2. Setup RecyclerView
        recyclerView = findViewById(R.id.rvHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WorkoutAdapter();
        recyclerView.setAdapter(adapter);

        // 3. Set Listener untuk Edit dan Delete
        adapter.setOnItemClickListener(new WorkoutAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Workout workout) {
                showEditDialog(workout);
            }

            @Override
            public void onDeleteClick(Workout workout) {
                showDeleteConfirmation(workout);
            }
        });

        // 4. Observe Data
        db.workoutDao().getAllWorkouts().observe(this, workouts -> {
            if (workouts != null) {
                adapter.setWorkoutList(workouts);
            }
        });
    }

    // Fungsi Pop-up untuk Edit Data dengan Dropdown
    private void showEditDialog(Workout workout) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Kemaskini Senaman");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_workout, null);

        // Inisialisasi View dalam Dialog
        AutoCompleteTextView autoCompleteEdit = view.findViewById(R.id.autoCompleteEditExercise);
        TextInputLayout layoutEditOther = view.findViewById(R.id.layoutEditOther);
        EditText etEditOther = view.findViewById(R.id.etEditOther);
        EditText etSets = view.findViewById(R.id.etEditSets);
        EditText etReps = view.findViewById(R.id.etEditReps);
        EditText etDur = view.findViewById(R.id.etEditDuration);

        // Setup Dropdown Array
        String[] exerciseItems = {
                "Push Up", "Sit Up", "Squat", "Plank", "Lunge",
                "Burpees", "Bench Press", "Deadlift", "Pull Up", "Dips",
                "Bicep Curl", "Tricep Extension", "Shoulder Press", "Leg Press", "Lain-lain"
        };
        ArrayAdapter<String> adapterItems = new ArrayAdapter<>(this, R.layout.list_item, exerciseItems);
        autoCompleteEdit.setAdapter(adapterItems);

        // Logik Semak Data Sedia Ada: Adakah ia dalam senarai dropdown?
        boolean isFoundInList = false;
        for (String item : exerciseItems) {
            if (item.equals(workout.getExerciseName())) {
                isFoundInList = true;
                break;
            }
        }

        if (isFoundInList) {
            autoCompleteEdit.setText(workout.getExerciseName(), false);
            layoutEditOther.setVisibility(View.GONE);
        } else {
            autoCompleteEdit.setText("Lain-lain", false);
            layoutEditOther.setVisibility(View.VISIBLE);
            etEditOther.setText(workout.getExerciseName());
        }

        // Listener untuk pilihan dropdown di dalam dialog
        autoCompleteEdit.setOnItemClickListener((parent, v, position, id) -> {
            String selected = parent.getItemAtPosition(position).toString();
            if (selected.equals("Lain-lain")) {
                layoutEditOther.setVisibility(View.VISIBLE);
            } else {
                layoutEditOther.setVisibility(View.GONE);
                etEditOther.setText("");
            }
        });

        // Set data statistik sedia ada
        etSets.setText(String.valueOf(workout.getSets()));
        etReps.setText(String.valueOf(workout.getReps()));
        etDur.setText(String.valueOf(workout.getDuration()));

        builder.setView(view);
        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String finalName;
            String selectedDropdown = autoCompleteEdit.getText().toString();

            if (selectedDropdown.equals("Lain-lain")) {
                finalName = etEditOther.getText().toString().trim();
            } else {
                finalName = selectedDropdown;
            }

            if (finalName.isEmpty()) {
                Toast.makeText(this, "Nama senaman tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kemaskini objek workout
            workout.setExerciseName(finalName);
            workout.setSets(Integer.parseInt(etSets.getText().toString()));
            workout.setReps(Integer.parseInt(etReps.getText().toString()));
            workout.setDuration(Integer.parseInt(etDur.getText().toString()));

            // Simpan perubahan ke Database
            new Thread(() -> {
                db.workoutDao().update(workout);
                runOnUiThread(() -> Toast.makeText(this, "Berjaya dikemaskini!", Toast.LENGTH_SHORT).show());
            }).start();
        });

        builder.setNegativeButton("Batal", null);
        builder.create().show();
    }

    private void showDeleteConfirmation(Workout workout) {
        new AlertDialog.Builder(this)
                .setTitle("Padam Rekod")
                .setMessage("Adakah anda pasti mahu memadam " + workout.getExerciseName() + "?")
                .setPositiveButton("Padam", (dialog, which) -> {
                    new Thread(() -> {
                        db.workoutDao().delete(workout);
                        runOnUiThread(() -> Toast.makeText(this, "Rekod telah dipadam", Toast.LENGTH_SHORT).show());
                    }).start();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}