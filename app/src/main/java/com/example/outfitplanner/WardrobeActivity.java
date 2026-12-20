package com.example.outfitplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class WardrobeActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnAddClothing;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wardrobe);

        recyclerView = findViewById(R.id.recyclerView);
        btnAddClothing = findViewById(R.id.btnAddClothing);

        databaseHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAddClothing.setOnClickListener(v ->
                startActivity(new Intent(this, AddClothingActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        ArrayList<String> clothes = databaseHelper.getAllClothes();

        recyclerView.setAdapter(new TextAdapter(clothes));

        if (clothes.isEmpty()) {
            Toast.makeText(this, "Your wardrobe is empty. Add clothes!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
