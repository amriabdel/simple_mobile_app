package com.example.easertask;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import android.widget.EditText;
import android.widget.Toast;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class TaskDescriptionActivity extends AppCompatActivity {

    private EditText taskTitleEditText;
    private int taskPosition;
    private static final int PICK_IMAGE_REQUEST = 1;

    private Uri selectedImageUri = null;  // For gallery images
    private static int selectedImageResId = -1;  // For predefined app images

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.descrip);

        selectedImageUri = null;  // Reset the gallery image URI
        selectedImageResId = -1;  // Reset the predefined image ID

        // Initialize views
        taskTitleEditText = findViewById(R.id.editTextText);

        // Handle "Back" button
        ImageButton backButton = findViewById(R.id.imageButton4);
        backButton.setOnClickListener(v -> finish());

        // Handle "Upload Image" button
        ImageButton uploadButton = findViewById(R.id.imageButton2);
        uploadButton.setOnClickListener(v -> showImageSelectionDialog());

        // Handle "Save" button
        ImageButton saveButton = findViewById(R.id.imageButton3);
        saveButton.setOnClickListener(v -> saveTask());

        // Pre-fill task title if editing
        Intent intent = getIntent();
        if (intent.hasExtra("task")) {
            String task = intent.getStringExtra("task");
            taskPosition = intent.getIntExtra("position", -1);
            taskTitleEditText.setText(task);  // Pre-fill task title
        } else {
            taskPosition = -1;  // New task
        }
    }

    // Show dialog for image selection (Gallery or App Images)
    private void showImageSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source");

        String[] options = {"Upload from Device", "Choose from App Images"};
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openImageChooser();  // Open gallery to choose an image
            } else if (which == 1) {
                showPredefinedImageSelection();  // Show predefined app images
            }
        });

        builder.show();
    }

    // Open the image chooser (Gallery)
    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    // Show predefined images to select from
    private void showPredefinedImageSelection() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image");

        // Array of predefined image resource IDs
        final int[] imageResources = {R.drawable.health, R.drawable.home, R.drawable.shop};
        String[] imageNames = {"Health", "Home", "Shop"};
        builder.setItems(imageNames, (dialog, which) -> {
            selectedImageResId = imageResources[which];  // Select predefined image
            selectedImageUri = null;  // Clear any gallery-selected image
        });

        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();  // Get the selected image URI from gallery
            selectedImageResId = -1;  // Reset predefined image ID
            // Save the selected image to internal storage
            try {
                String savedImagePath = saveImageToInternalStorage(selectedImageUri);
                selectedImageUri = Uri.parse(savedImagePath);  // Update URI with the saved path
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Save the selected image to internal storage and return the file path
    private String saveImageToInternalStorage(Uri imageUri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(imageUri);
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

        // Create a unique filename for the image
        String fileName = UUID.randomUUID().toString() + ".png";
        File directory = getFilesDir();  // Internal storage directory
        File imageFile = new File(directory, fileName);

        FileOutputStream fos = new FileOutputStream(imageFile);
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);  // Save the image as JPEG
        fos.close();

        return imageFile.getAbsolutePath();  // Return the path of the saved image
    }

    private void saveTask() {
        String updatedTaskTitle = taskTitleEditText.getText().toString();
        String taskDescription = ((EditText) findViewById(R.id.editTextTextMultiLine3)).getText().toString();
        String startDate = ((EditText) findViewById(R.id.editTextDate)).getText().toString();
        String dueDate = ((EditText) findViewById(R.id.editTextDate2)).getText().toString();

        if (updatedTaskTitle.isEmpty()) {
            Toast.makeText(this, "Task title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass the result back to MainActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("updatedTask", updatedTaskTitle);
        resultIntent.putExtra("taskDescription", taskDescription);
        resultIntent.putExtra("startDate", startDate);
        resultIntent.putExtra("dueDate", dueDate);
        resultIntent.putExtra("position", taskPosition);

        // Pass the selected image
        if (selectedImageUri != null) {
            resultIntent.putExtra("selectedImageUri", selectedImageUri.toString());
        } else if (selectedImageResId != -1) {
            resultIntent.putExtra("selectedImageResId", selectedImageResId);
        }

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}



