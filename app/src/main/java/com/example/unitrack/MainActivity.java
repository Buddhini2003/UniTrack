package com.example.unitrack;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final String[] filters = {"All", "Today", "This week", "Done"};
    private final List<String> subjectFilter = new ArrayList<>();

    private DBHelper db;
    private TaskAdapter adapter;
    private Spinner spFilter, spSubjectFilter;
    private TextView tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        db = new DBHelper(this);
        spFilter = findViewById(R.id.spFilter);
        spSubjectFilter = findViewById(R.id.spSubjectFilter);
        tvSummary = findViewById(R.id.tvSummary);
        RecyclerView rv = findViewById(R.id.rvTasks);
        Button btnAdd = findViewById(R.id.btnAdd);

        subjectFilter.add("All subjects");
        for (String s : Task.SUBJECTS) subjectFilter.add(s);

        spFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, filters));
        spSubjectFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, subjectFilter));

        adapter = new TaskAdapter(new ArrayList<>(), new TaskAdapter.Listener() {
            @Override
            public void onEdit(Task t) {
                Intent i = new Intent(MainActivity.this, AddTaskActivity.class);
                i.putExtra("task_id", t.id);
                startActivity(i);
            }

            @Override
            public void onDelete(Task t) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete task?")
                        .setMessage(t.title)
                        .setPositiveButton("Delete", (d, w) -> {
                            ReminderHelper.cancel(MainActivity.this, t.id);
                            db.deleteTask(t.id);
                            loadTasks();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }

            @Override
            public void onDoneChanged(Task t, boolean done) {
                db.setDone(t.id, done);
                if (done) {
                    ReminderHelper.cancel(MainActivity.this, t.id);
                } else {
                    Task updated = db.getTask(t.id);
                    if (updated != null) ReminderHelper.schedule(MainActivity.this, updated);
                }
                loadTasks();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        AdapterView.OnItemSelectedListener changeListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                        loadTasks();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> p) {
                    }
                };
        spFilter.setOnItemSelectedListener(changeListener);
        spSubjectFilter.setOnItemSelectedListener(changeListener);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        List<Task> all = db.getTasks();
        List<Task> shown = new ArrayList<>();

        String today = DateUtil.today();
        String weekEnd = DateUtil.daysFromToday(6);
        String filter = spFilter.getSelectedItem().toString();
        String subject = spSubjectFilter.getSelectedItem().toString();
        int doneCount = 0;

        for (Task t : all) {
            if (t.done == 1) doneCount++;
            if (!subject.equals("All subjects") && !t.subject.equals(subject)) continue;

            boolean ok;
            switch (filter) {
                case "Today":
                    ok = t.done == 0 && t.dueDate.equals(today);
                    break;
                case "This week":
                    ok = t.done == 0 && t.dueDate.compareTo(today) >= 0
                            && t.dueDate.compareTo(weekEnd) <= 0;
                    break;
                case "Done":
                    ok = t.done == 1;
                    break;
                default:
                    ok = true;
            }
            if (ok) shown.add(t);
        }

        adapter.setData(shown);
        tvSummary.setText(doneCount + " / " + all.size() + " tasks done");
    }
}