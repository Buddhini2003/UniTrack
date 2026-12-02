package com.example.unitrack;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private final String[] types = {"Assignment", "Exam", "Lab", "Quiz"};
    private final String[] reminders = {
            "No reminder", "On due day (8 AM)",
            "1 day before (8 AM)", "Test: after 1 minute"
    };

    private EditText etTitle;
    private Spinner spType, spSubject, spReminder;
    private Button btnDate, btnSave;
    private DBHelper db;
    private int taskId = -1;
    private int doneValue = 0;
    private String dueDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DBHelper(this);
        etTitle = findViewById(R.id.etTitle);
        spType = findViewById(R.id.spType);
        spSubject = findViewById(R.id.spSubject);
        spReminder = findViewById(R.id.spReminder);
        btnDate = findViewById(R.id.btnDate);
        btnSave = findViewById(R.id.btnSave);

        spType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));
        spSubject.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Task.SUBJECTS));
        spReminder.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, reminders));

        taskId = getIntent().getIntExtra("task_id", -1);
        if (taskId != -1) {
            Task t = db.getTask(taskId);
            if (t != null) {
                etTitle.setText(t.title);
                spType.setSelection(indexOf(types, t.type));
                spSubject.setSelection(indexOf(Task.SUBJECTS, t.subject));
                spReminder.setSelection(t.reminder);
                dueDate = t.dueDate;
                doneValue = t.done;
                btnDate.setText(dueDate);
                btnSave.setText("Update Task");
            }
        }

        btnDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private int indexOf(String[] arr, String value) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equals(value)) return i;
        }
        return 0;
    }

    private void showDatePicker() {
        Calendar c = dueDate.isEmpty() ? Calendar.getInstance() : DateUtil.parse(dueDate);
        new DatePickerDialog(this, (view, y, m, d) -> {
            dueDate = DateUtil.format(y, m, d);
            btnDate.setText(dueDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Enter a title");
            return;
        }
        if (dueDate.isEmpty()) {
            Toast.makeText(this, "Select a due date", Toast.LENGTH_SHORT).show();
            return;
        }

        Task t = new Task(taskId == -1 ? 0 : taskId, title,
                spSubject.getSelectedItem().toString(),
                spType.getSelectedItem().toString(),
                dueDate, spReminder.getSelectedItemPosition(), doneValue);

        if (taskId == -1) {
            t.id = (int) db.addTask(t);
        } else {
            db.updateTask(t);
        }
        ReminderHelper.schedule(this, t);
        finish();
    }
}