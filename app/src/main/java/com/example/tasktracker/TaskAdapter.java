package com.example.tasktracker;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.HashMap;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    Context context;
    ArrayList<HashMap<String, String>> list;
    DatabaseHelper dbHelper;

    public TaskAdapter(Context context, ArrayList<HashMap<String, String>> list, DatabaseHelper dbHelper) {
        this.context = context;
        this.list = list;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public TaskAdapter.TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @SuppressLint("ResourceType")
    @Override
    public void onBindViewHolder(@NonNull TaskAdapter.TaskViewHolder holder, int position) {
        HashMap<String, String> map = list.get(position);
        holder.tvName.setText(map.get("name"));
        holder.tvDate.setText(map.get("due_date"));
        String priority = map.get("priority");
        holder.priorityChip.setText(priority);

        switch (priority) {
            case "High":
                holder.priorityChip.setChipBackgroundColorResource(R.color.red);
                break;
            case "Medium":
                holder.priorityChip.setChipBackgroundColorResource(R.color.yellow);
                break;
            case "Low":
                holder.priorityChip.setChipBackgroundColorResource(R.color.green);
                break;
        }

        holder.cardView.setOnClickListener(v -> {
            if (holder.tvName.getMaxLines() == 3) {
                holder.tvName.setMaxLines(Integer.MAX_VALUE);
            } else {
                holder.tvName.setMaxLines(3);
            }
        });

        holder.ibEdit.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            HashMap<String, String> data = list.get(pos);
            showEditDialog(pos, data, data.get("id"));
        });

        holder.ibDelete.setOnClickListener(v -> {

            int pos = holder.getAdapterPosition();
            HashMap<String, String> data = list.get(pos);
            String id = data.get("id");
            String task = data.get("name");
            SpannableString title = new SpannableString("Delete Task!");
            title.setSpan(new ForegroundColorSpan(Color.RED), 0, title.length(), 0);
            new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setMessage("Are you sure you want to delete this task?")
                    .setIcon(R.drawable.warning)
                    .setPositiveButton("Yes", (dialog, which) -> {
                        dbHelper.deleteTask(id);
                        list.remove(pos);
                        notifyItemRemoved(pos);
                        Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate;
        ImageButton ibEdit, ibDelete;
        Chip priorityChip;
        MaterialCardView cardView;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTaskTitle);
            tvDate = itemView.findViewById(R.id.tvDueDate);
            ibEdit = itemView.findViewById(R.id.btnEdit);
            ibDelete = itemView.findViewById(R.id.btnDelete);
            priorityChip = itemView.findViewById(R.id.priorityChip);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }

    private void showEditDialog(int position, HashMap<String, String> map, String id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit, null);
        EditText etTask = view.findViewById(R.id.etTask);

        // old data show
        etTask.setText(map.get("name"));
        builder.setView(view);
        builder.setPositiveButton("Update", (dialog, which) -> {
            String newTask = etTask.getText().toString();

            // DB update
            dbHelper.editTask(id, newTask);

            // list update
            map.put("name", newTask);
            notifyItemChanged(position);
            Toast.makeText(context, "Updated", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
