package com.example.fitnessworkoutrepstracker;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface WorkoutDao {

    @Insert
    void insert(Workout workout);

    @Update
    void update(Workout workout);

    @Delete
    void  delete(Workout workout);

    // Mengambil semua data disusun mengikut tarikh terbaru
    @Query("SELECT * FROM workout_table ORDER BY dateMillis DESC")
    LiveData<List<Workout>> getAllWorkouts();

    // Untuk Ringkasan Mingguan: Mengira jumlah senaman dalam 7 hari terakhir
    @Query("SELECT COUNT(*) FROM workout_table WHERE dateMillis >= :startOfWeek")
    int getWeeklyCount(long startOfWeek);
}