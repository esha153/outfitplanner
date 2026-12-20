
package com.example.outfitplanner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddClothingActivity extends AppCompatActivity {

    EditText etName, etColor;
    Spinner spinnerCategory;
    TextView tvImage;
    Button btnChooseImage, btnSave;

    String imageUri = "";
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_clothing);

        etName = findViewById(R.id.etName);
        etColor = findViewById(R.id.etColor);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvImage = findViewById(R.id.tvImage);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSave = findViewById(R.id.btnSave);

        databaseHelper = new DatabaseHelper(this);

        String[] categories = {
                "Top",
                "Bottom",
                "Shoes",
                "Outerwear",
                "Accessories"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategory.setAdapter(adapter);

        btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

            startActivityForResult(intent, 100);
        });

        btnSave.setOnClickListener(v -> saveClothing());
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            Uri selectedImage = data.getData();

            imageUri = selectedImage.toString();

            try {
                getContentResolver().takePersistableUriPermission(
                        selectedImage,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                tvImage.setText("Image selected successfully!");

            } catch (SecurityException e) {
                tvImage.setText("Image selected, but access could not be saved.");
            }
        }
    }

    private void saveClothing() {

        String name = etName.getText().toString().trim();
        String color = etColor.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || color.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter clothing name and color",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean result = databaseHelper.addClothing(
                name,
                category,
                color,
                imageUri
        );

        if (result) {
            Toast.makeText(
                    this,
                    "Clothing saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {
            Toast.makeText(
                    this,
                    "Unable to save clothing",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
