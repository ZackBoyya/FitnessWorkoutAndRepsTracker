package com.example.fitnessworkoutrepstracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "workout_table")
public class Workout {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String exerciseName;
    private int sets;
    private int reps;
    private long dateMillis;
    private int duration;

    // Constructor
    public Workout(String exerciseName, int sets, int reps, int duration, long dateMillis) {
        this.exerciseName = exerciseName;
        this.sets = sets;
        this.reps = reps;
        this.duration = duration;
        this.dateMillis = dateMillis;
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public String getExerciseName() { return exerciseName; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public int getDuration() { return duration; }
    public long getDateMillis() { return dateMillis; }

    // --- SETTERS (Penting untuk fungsi Edit) ---
    public void setId(int id) {
        this.id = id;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }
}