
package com.example.outfitplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OutfitPlannerActivity extends AppCompatActivity {

    Spinner spinnerOccasion, spinnerTop, spinnerBottom, spinnerShoes;

    Button btnSaveOutfit, btnSuggestOutfit;

    TextView tvPreviewOccasion, tvPreviewTop, tvPreviewBottom;
    TextView tvPreviewShoes, tvOutfitSummary, tvSmartSuggestion;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outfit_planner);

        // Initialize Spinners
        spinnerOccasion = findViewById(R.id.spinnerOccasion);
        spinnerTop = findViewById(R.id.spinnerTop);
        spinnerBottom = findViewById(R.id.spinnerBottom);
        spinnerShoes = findViewById(R.id.spinnerShoes);

        // Initialize Buttons
        btnSaveOutfit = findViewById(R.id.btnSaveOutfit);
        btnSuggestOutfit = findViewById(R.id.btnSuggestOutfit);

        // Initialize Preview TextViews
        tvPreviewOccasion = findViewById(R.id.tvPreviewOccasion);
        tvPreviewTop = findViewById(R.id.tvPreviewTop);
        tvPreviewBottom = findViewById(R.id.tvPreviewBottom);
        tvPreviewShoes = findViewById(R.id.tvPreviewShoes);
        tvOutfitSummary = findViewById(R.id.tvOutfitSummary);

        tvSmartSuggestion = findViewById(R.id.tvSmartSuggestion);

        databaseHelper = new DatabaseHelper(this);

        // Occasion Options
        setSpinner(spinnerOccasion, new String[]{
                "Casual", "University", "Office",
                "Party", "Wedding", "Formal"
        });

        // Load Clothes
        loadClothingOptions();

        // Update preview when selection changes
        AdapterView.OnItemSelectedListener previewListener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view,
                                               int position,
                                               long id) {
                        updatePreview();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                };

        spinnerOccasion.setOnItemSelectedListener(previewListener);
        spinnerTop.setOnItemSelectedListener(previewListener);
        spinnerBottom.setOnItemSelectedListener(previewListener);
        spinnerShoes.setOnItemSelectedListener(previewListener);

        // Save Outfit
        btnSaveOutfit.setOnClickListener(v -> saveOutfit());

        // Smart Outfit Suggestion
        btnSuggestOutfit.setOnClickListener(v -> suggestOutfit());
    }

    private void setSpinner(Spinner spinner, String[] values) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                values
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    private void loadClothingOptions() {

        setClothingSpinner(spinnerTop, "Top");
        setClothingSpinner(spinnerBottom, "Bottom");
        setClothingSpinner(spinnerShoes, "Shoes");
    }

    private void setClothingSpinner(Spinner spinner, String category) {

        ArrayList<String> items = databaseHelper.getClothes(category);

        if (items.isEmpty()) {
            items.add("No " + category + " available");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                items
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && spinnerTop != null) {
            loadClothingOptions();
            updatePreview();
        }
    }

    private String getSelected(Spinner spinner) {

        if (spinner.getSelectedItem() == null) {
            return "Not selected";
        }

        return spinner.getSelectedItem().toString();
    }

    // Live Outfit Preview
    private void updatePreview() {

        String occasion = getSelected(spinnerOccasion);
        String top = getSelected(spinnerTop);
        String bottom = getSelected(spinnerBottom);
        String shoes = getSelected(spinnerShoes);

        tvPreviewOccasion.setText("Occasion: " + occasion);
        tvPreviewTop.setText("Top: " + top);
        tvPreviewBottom.setText("Bottom: " + bottom);
        tvPreviewShoes.setText("Shoes: " + shoes);

        tvOutfitSummary.setText(
                "Your selected outfit is for " + occasion +
                        ". You can change any item before saving."
        );
    }

    // SMART OUTFIT SUGGESTION
    private void suggestOutfit() {

        ArrayList<String[]> tops =
                databaseHelper.getClothingDetails("Top");

        ArrayList<String[]> bottoms =
                databaseHelper.getClothingDetails("Bottom");

        ArrayList<String[]> shoes =
                databaseHelper.getClothingDetails("Shoes");

        if (tops.isEmpty() || bottoms.isEmpty() || shoes.isEmpty()) {

            tvSmartSuggestion.setText(
                    "Please add at least one Top, Bottom and Shoes " +
                            "to your wardrobe first."
            );

            return;
        }

        String[] bestTop = null;
        String[] bestBottom = null;
        String[] bestShoes = null;

        int bestScore = -100;

        for (String[] top : tops) {

            for (String[] bottom : bottoms) {

                for (String[] shoe : shoes) {

                    int score =
                            colorScore(top[1], bottom[1]) +
                                    colorScore(bottom[1], shoe[1]) +
                                    colorScore(top[1], shoe[1]);

                    if (score > bestScore) {

                        bestScore = score;

                        bestTop = top;
                        bestBottom = bottom;
                        bestShoes = shoe;
                    }
                }
            }
        }

        if (bestTop != null) {

            selectClothing(spinnerTop, bestTop[0]);
            selectClothing(spinnerBottom, bestBottom[0]);
            selectClothing(spinnerShoes, bestShoes[0]);

            updatePreview();

            tvSmartSuggestion.setText(
                    "YOUR SMART OUTFIT SUGGESTION\n\n" +

                            "Top: " + bestTop[0] +
                            " (" + bestTop[1] + ")\n\n" +

                            "Bottom: " + bestBottom[0] +
                            " (" + bestBottom[1] + ")\n\n" +

                            "Shoes: " + bestShoes[0] +
                            " (" + bestShoes[1] + ")\n\n" +

                            "Occasion: " + getSelected(spinnerOccasion) +

                            "\n\nYour matching outfit is ready! " +
                            "Press SAVE MY OUTFIT to save it."
            );

        }
    }

    // Color Matching Logic
    private int colorScore(String color1, String color2) {

        String c1 = color1.trim().toLowerCase();
        String c2 = color2.trim().toLowerCase();

        if (c1.isEmpty() || c2.isEmpty()) {
            return 0;
        }

        if (c1.equals(c2)) {
            return -2;
        }

        String[] neutrals = {
                "black", "white", "grey", "gray",
                "beige", "cream", "brown", "navy"
        };

        boolean neutral1 = false;
        boolean neutral2 = false;

        for (String color : neutrals) {

            if (c1.equals(color)) {
                neutral1 = true;
            }

            if (c2.equals(color)) {
                neutral2 = true;
            }
        }

        if (neutral1 && neutral2) {
            return 3;
        }

        if (neutral1 || neutral2) {
            return 2;
        }

        return 1;
    }

    // Select Suggested Clothes
    private void selectClothing(Spinner spinner, String name) {

        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();

        for (int i = 0; i < adapter.getCount(); i++) {

            if (adapter.getItem(i).toString().equals(name)) {

                spinner.setSelection(i);
                return;
            }
        }
    }

    // Save Outfit
    private void saveOutfit() {

        String occasion = getSelected(spinnerOccasion);
        String top = getSelected(spinnerTop);
        String bottom = getSelected(spinnerBottom);
        String shoes = getSelected(spinnerShoes);

        if (top.startsWith("No ") ||
                bottom.startsWith("No ") ||
                shoes.startsWith("No ") ||
                top.equals("Not selected") ||
                bottom.equals("Not selected") ||
                shoes.equals("Not selected")) {

            Toast.makeText(
                    this,
                    "Please add Top, Bottom and Shoes first.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        boolean result = databaseHelper.saveOutfit(
                occasion, top, bottom, shoes
        );

        if (result) {

            Toast.makeText(
                    this,
                    "Outfit saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save outfit.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
