package com.example.easertask;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {

    public static final int REQUEST_CODE_EDIT_TASK = 1;
    private ArrayList<String> tasksArray;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // If savedInstanceState is not null, restore the tasksArray
        if (savedInstanceState != null) {
            tasksArray = savedInstanceState.getStringArrayList("tasks");
        } else {
            // Initialize the task list as empty
            tasksArray = new ArrayList<>();
        }

        // Set up the ListView and adapter
        ListView listView = findViewById(R.id.lt);
        adapter = new TaskAdapter(this, R.layout.activity_titre, tasksArray, this);
        listView.setAdapter(adapter);


        // Button for adding a new task
        Button addTaskButton = findViewById(R.id.button2);
        addTaskButton.setOnClickListener(v -> {
            // Start TaskDescriptionActivity to create a new task
            Intent intent = new Intent(MainActivity.this, TaskDescriptionActivity.class);
            intent.putExtra("position", -1);  // Pass -1 to indicate this is a new task
            startActivityForResult(intent, REQUEST_CODE_EDIT_TASK);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the current task list so it can be restored when the activity is recreated
        outState.putStringArrayList("tasks", tasksArray);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT_TASK && resultCode == RESULT_OK && data != null) {
            if (data.hasExtra("updatedTask")) {
                String updatedTask = data.getStringExtra("updatedTask");
                int position = data.getIntExtra("position", -1);

                if (position == -1 && updatedTask != null) {
                    // Add new task
                    tasksArray.add(updatedTask);
                    adapter.taskImagePaths.add(null);
                    adapter.taskImageResIds.add(-1);
                    adapter.taskDescriptions.add("");  // Add placeholders for new task details
                    adapter.taskStartDates.add("");
                    adapter.taskDueDates.add("");
                    position = tasksArray.size() - 1;
                } else if (updatedTask != null) {
                    // Update existing task
                    tasksArray.set(position, updatedTask);
                }

                // Handle the saved image path or resource ID
                String savedImagePath = data.getStringExtra("selectedImageUri");
                int imageResId = data.getIntExtra("selectedImageResId", -1);

                if (savedImagePath != null) {
                    adapter.updateTaskImage(position, savedImagePath, -1);  // Update with gallery image
                } else if (imageResId != -1) {
                    adapter.updateTaskImage(position, null, imageResId);  // Update with predefined app image
                }

                // Handle task description, start date, and due date
                String taskDescription = data.getStringExtra("taskDescription");
                String startDate = data.getStringExtra("startDate");
                String dueDate = data.getStringExtra("dueDate");

                if (position != -1) {
                    adapter.updateTaskDetails(position, taskDescription != null ? taskDescription : "",
                            startDate != null ? startDate : "",
                            dueDate != null ? dueDate : "");
                }

                // Notify the adapter
                adapter.notifyDataSetChanged();
            }
        }
    }



    public void onTaskClick(String title, String description, String startDate, String dueDate) {
        // Show a dialog or a new activity with the task details
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage("Description: " + description + "\nStart Date: " + startDate + "\nDue Date: " + dueDate);
        builder.setPositiveButton("OK", null);
        builder.show();
    }
}









