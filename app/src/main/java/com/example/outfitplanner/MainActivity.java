
package com.example.outfitplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnWardrobe, btnPlanOutfit, btnSavedOutfits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnWardrobe = findViewById(R.id.btnWardrobe);
        btnPlanOutfit = findViewById(R.id.btnPlanOutfit);
        btnSavedOutfits = findViewById(R.id.btnSavedOutfits);

        btnWardrobe.setOnClickListener(v ->
                startActivity(new Intent(this, WardrobeActivity.class)));

        btnPlanOutfit.setOnClickListener(v ->
                startActivity(new Intent(this, OutfitPlannerActivity.class)));

        btnSavedOutfits.setOnClickListener(v ->
                startActivity(new Intent(this, SavedOutfitsActivity.class)));
    }
}
