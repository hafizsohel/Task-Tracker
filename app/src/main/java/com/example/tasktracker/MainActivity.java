package com.example.tasktracker;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tasktracker.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;


public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private ActivityMainBinding binding;
    private TaskAdapter adapter;
    private DatabaseHelper dbHelper;
    ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dbHelper = new DatabaseHelper(MainActivity.this);

        binding.fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AddTaskDialog dialog = new AddTaskDialog();
                dialog.show(getSupportFragmentManager(), "AddTask");
            }

        });

        binding.recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, arrayList, dbHelper);
        binding.recyclerTasks.setAdapter(adapter);
        loadData();

        String[] sortOptions = {"Priority (High → Low)", "Date (Newest)", "Date (Oldest)"};
        ArrayAdapter<String> adapterSort = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                sortOptions
        );
        binding.spinnerSort.setAdapter(adapterSort);
        binding.spinnerSort.setOnItemClickListener((parent, view, position, id) -> {

            if (position == 0) {
                sortByPriority();
            } else if (position == 1) {
                sortByDateNewest();
            } else if (position == 2) {
                sortByDateOldest();
            }
            adapter.notifyDataSetChanged();
        });
    }

    public Cursor loadData() {
        Cursor cursor = dbHelper.getAllTasks();
        arrayList.clear();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String due_date = cursor.getString(2);
                String priority = cursor.getString(3);
                HashMap<String, String> map = new HashMap<>();
                map.put("id", "" + id);
                map.put("name", name);
                map.put("due_date", due_date);
                map.put("priority", priority);

                arrayList.add(map);
            }

            adapter.notifyDataSetChanged();
            cursor.close();
        }
        return cursor;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private int getPriorityValue(String priority) {
        switch (priority) {
            case "High":
                return 1;
            case "Medium":
                return 2;
            case "Low":
                return 3;
            default:
                return 4;
        }
    }

    private void sortByDateNewest() {
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        Collections.sort(arrayList, (a, b) -> {
            try {
                Date d1 = sdf.parse(a.get("due_date"));
                Date d2 = sdf.parse(b.get("due_date"));
                return d2.compareTo(d1); // newest first
            } catch (Exception e) {
                return 0;
            }
        });
    }

    private void sortByDateOldest() {
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        Collections.sort(arrayList, (a, b) -> {
            try {
                Date d1 = sdf.parse(a.get("due_date"));
                Date d2 = sdf.parse(b.get("due_date"));

                return d1.compareTo(d2);
            } catch (Exception e) {
                return 0;
            }
        });
    }

    private void sortByPriority() {
        Collections.sort(arrayList, (a, b) ->
                getPriorityValue(a.get("priority")) - getPriorityValue(b.get("priority"))
        );
    }
}