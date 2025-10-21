package com.example.easertask;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;


import androidx.annotation.NonNull;

import java.util.ArrayList;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.File;
import java.util.Collections;

public class TaskAdapter extends ArrayAdapter<String> {

    private Context mContext;
    private int resource;
    private ArrayList<String> values;
    ArrayList<String> taskImagePaths;  // Store image paths for gallery images
    ArrayList<Integer> taskImageResIds;  // Store resource IDs for predefined app images
    ArrayList<String> taskDescriptions;
    ArrayList<String> taskStartDates;
    ArrayList<String> taskDueDates;

    public TaskAdapter(Context context, int resource, ArrayList<String> values, MainActivity mainActivity) {
        super(context, resource, values);
        this.mContext = context;
        this.resource = resource;
        this.values = values;
        this.taskImagePaths = new ArrayList<>();
        this.taskImageResIds = new ArrayList<>();

// Initialize arrays for task details
        this.taskDescriptions = new ArrayList<>(Collections.nCopies(values.size(), ""));
        this.taskStartDates = new ArrayList<>(Collections.nCopies(values.size(), ""));
        this.taskDueDates = new ArrayList<>(Collections.nCopies(values.size(), ""));
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View itemView =inflater.inflate(resource, parent, false);

        // Get the task title
        String task = values.get(position);

        // Set task title
        TextView titre = itemView.findViewById(R.id.textView);
        titre.setText(task);

        // Set the ImageView for the task
        ImageView taskImageView = itemView.findViewById(R.id.imageView);

        // Always reset the image to the default first
        taskImageView.setImageResource(R.drawable.et);

        // Load the gallery image if available
        if (taskImagePaths.get(position) != null ) {
            Bitmap bitmap = BitmapFactory.decodeFile(taskImagePaths.get(position));  // Load from internal storage
            if (bitmap != null) {
                taskImageView.setImageBitmap(bitmap);  // Set the bitmap from internal storage
            }
        }
        // Otherwise, load the predefined image if available
        else if (taskImageResIds.get(position) != -1 ) {
            taskImageView.setImageResource(taskImageResIds.get(position));  // Set predefined image
        }

        // Find the Modify button (ImageButton) for each task
        ImageButton modifyButton = itemView.findViewById(R.id.imageButton);

        // Set OnClickListener for the Modify button
        modifyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the modify/delete options for the clicked task
                showModifyDeleteOptions(task, position); // Pass the position to track the task
            }
        });

        itemView.setOnClickListener(v -> {
            // Show task details when clicked
            String title = values.get(position);
            String description = taskDescriptions.get(position);
            String startDate = taskStartDates.get(position);
            String dueDate = taskDueDates.get(position);
            ((MainActivity) mContext).onTaskClick(title, description, startDate, dueDate);
        });

        return itemView;
    }

    // Method to update task image (either from internal storage or predefined image)
    public void updateTaskImage(int position, String imagePath, int imageResId) {
        taskImagePaths.set(position, imagePath);  // Set the path for gallery image
        taskImageResIds.set(position, imageResId);  // Set the resource ID for predefined app images
    }

    public void updateTaskDetails(int position, String description, String startDate, String dueDate) {
        if (position < taskDescriptions.size()) {
            taskDescriptions.set(position, description);
            taskStartDates.set(position, startDate);
            taskDueDates.set(position, dueDate);
        }
    }
    // Method to show dialog with Modify and Delete options
    private void showModifyDeleteOptions(String task, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Choose an option");
        builder.setItems(new CharSequence[]{"Modify Task", "Delete Task"}, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    // Modify Task option clicked
                    modifyTask(task, position);
                } else if (which == 1) {
                    // Delete Task option clicked
                    deleteTask(task);
                }
            }
        });
        builder.show();
    }

    // Handle Modify Task action
    private void modifyTask(String task, int position) {
        // Example: Start TaskDescriptionActivity for editing the task
        Intent intent = new Intent(mContext, TaskDescriptionActivity.class);
        intent.putExtra("task", task); // Pass task data to edit
        intent.putExtra("position", position); // Pass task position
        ((MainActivity) mContext).startActivityForResult(intent, MainActivity.REQUEST_CODE_EDIT_TASK); // Start for result
    }

    // Handle Delete Task action
    private void deleteTask(String task) {
        // Show confirmation dialog for deleting the task
        new AlertDialog.Builder(mContext)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Perform the task deletion
                        values.remove(task); // Remove the task from the list
                        notifyDataSetChanged(); // Notify the adapter to refresh the list
                        Toast.makeText(mContext, "Task deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}



