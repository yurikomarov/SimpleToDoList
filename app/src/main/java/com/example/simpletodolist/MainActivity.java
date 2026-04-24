package com.example.simpletodolist;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> taskList;
    private ArrayAdapter<String> adapter;
    private ListView listView;
    private EditText editTextTask;
    private Button buttonAdd;

    private SharedPreferences sharedPreferences;
    private final String PREFS_NAME = "TodoPrefs";
    private final String KEY_TASKS = "tasks_set";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listViewTasks);
        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);

        taskList = new ArrayList<>();
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        loadTasks();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, taskList);
        listView.setAdapter(adapter);

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String task = editTextTask.getText().toString().trim();
                if (!task.isEmpty()) {
                    taskList.add(task);
                    adapter.notifyDataSetChanged();
                    editTextTask.setText("");
                    saveTasks();
                }
            }
        });

        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                showDeleteDialog(position);
                return true;
            }
        });
    }

    private void showDeleteDialog(final int position) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить задачу")
                .setMessage("Удалить \"" + taskList.get(position) + "\"?")
                .setPositiveButton("Да", (dialog, which) -> {
                    taskList.remove(position);
                    adapter.notifyDataSetChanged();
                    saveTasks();
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void saveTasks() {
        Set<String> set = new HashSet<>(taskList);
        sharedPreferences.edit().putStringSet(KEY_TASKS, set).apply();
    }

    private void loadTasks() {
        Set<String> set = sharedPreferences.getStringSet(KEY_TASKS, null);
        if (set != null) {
            taskList.clear();
            taskList.addAll(set);
        } else {
        }
    }
}