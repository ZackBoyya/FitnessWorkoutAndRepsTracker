package com.example.fitnessworkoutrepstracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView; // Tambah ini
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutHolder> {
    private List<Workout> workouts = new ArrayList<>();
    private OnItemClickListener listener; // Tambah listener untuk Edit/Delete

    // Interface untuk berkomunikasi dengan Activity
    public interface OnItemClickListener {
        void onEditClick(Workout workout);
        void onDeleteClick(Workout workout);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkoutHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutHolder holder, int position) {
        Workout current = workouts.get(position);
        holder.tvName.setText(current.getExerciseName());
        holder.tvDetails.setText(current.getSets() + " Sets x " + current.getReps() +
                " Reps (" + current.getDuration() + " min)");

        // Logik klik ikon Edit
        holder.ivEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(current);
            }
        });

        // Logik klik ikon Delete
        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(current);
            }
        });
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    public void setWorkoutList(List<Workout> workouts) {
        this.workouts = workouts;
        notifyDataSetChanged();
    }

    class WorkoutHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvDetails;
        private ImageView ivEdit, ivDelete; // Tambah ImageView

        public WorkoutHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvExName);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            ivEdit = itemView.findViewById(R.id.ivEdit); // Pastikan ID ini sama dalam item_workout.xml
            ivDelete = itemView.findViewById(R.id.ivDelete); // Pastikan ID ini sama dalam item_workout.xml
        }
    }
}