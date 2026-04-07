package com.example.tasktracker;

import static android.content.ContentValues.TAG;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.example.tasktracker.databinding.DialogAddTaskBinding;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;

public class AddTaskDialog extends DialogFragment {
    private DialogAddTaskBinding binding;
    DatabaseHelper dbHelper;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        binding = DialogAddTaskBinding.inflate(getLayoutInflater());
        dbHelper = new DatabaseHelper(requireContext());

        AutoCompleteTextView etPriority = binding.etPriority;
        ArrayList<String> categoryList = dbHelper.getAllPriorites();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_dropdown_item_1line, categoryList
        );

        etPriority.setAdapter(adapter);
        etPriority.setOnTouchListener((v, event) -> {
            etPriority.showDropDown();
            return false;
        });

        updateUI();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_task, null);
        return new AlertDialog.Builder(getContext()).setView(binding.getRoot()).create();
    }

    public void updateUI() {
        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InsertData();

            }
        });

        binding.etDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker(binding.etDueDate);
            }
        });
    }

    public void InsertData() {
        String name = binding.etTaskName.getText().toString();
        String date = binding.etDueDate.getText().toString();
        String priority = binding.etPriority.getText().toString();
        dbHelper.insertTask(name, date, priority);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadData();
        }
        Toast.makeText(getContext(), "Added!", Toast.LENGTH_SHORT).show();
        dismiss();
    }

    public void showDatePicker(TextInputEditText etDate) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialogDate = new DatePickerDialog(
                getContext(),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    etDate.setText(date);
                },
                year, month, day
        );
        dialogDate.show();
    }
}