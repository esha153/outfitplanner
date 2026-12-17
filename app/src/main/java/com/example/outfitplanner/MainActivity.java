package com.example.outfitplanner;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    LinearLayout btnWardrobe, btnPlanOutfit, btnSavedOutfits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnWardrobe = findViewById(R.id.btnWardrobe);
        btnPlanOutfit = findViewById(R.id.btnPlanOutfit);
        btnSavedOutfits = findViewById(R.id.btnSavedOutfits);

        btnWardrobe.setOnClickListener(v ->
                Toast.makeText(this, "My Wardrobe", Toast.LENGTH_SHORT).show());

        btnPlanOutfit.setOnClickListener(v ->
                Toast.makeText(this, "Plan an Outfit", Toast.LENGTH_SHORT).show());

        btnSavedOutfits.setOnClickListener(v ->
                Toast.makeText(this, "My Saved Outfits", Toast.LENGTH_SHORT).show());
    }
}
