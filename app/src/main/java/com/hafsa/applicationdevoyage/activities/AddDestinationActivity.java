package com.hafsa.applicationdevoyage.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.models.Destination;

public class AddDestinationActivity extends AppCompatActivity {

    private TextInputEditText etName, etCountry, etDescription, etImageUrl,
            etLatitude, etLongitude, etCategory, etRating, etSeason;
    private ProgressBar progressBar;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_destination);

        // Initialisation de Realtime Database
        mDatabase = FirebaseDatabase.getInstance().getReference("destinations");

        // Configuration de la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Ajouter une destination");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Liaison des vues
        etName        = findViewById(R.id.et_name);
        etCountry     = findViewById(R.id.et_country);
        etDescription = findViewById(R.id.et_description);
        etImageUrl    = findViewById(R.id.et_image_url);
        etLatitude    = findViewById(R.id.et_latitude);
        etLongitude   = findViewById(R.id.et_longitude);
        etCategory    = findViewById(R.id.et_category);
        etRating      = findViewById(R.id.et_rating);
        etSeason      = findViewById(R.id.et_season);
        progressBar   = findViewById(R.id.progress_bar);

        MaterialButton btnSave = findViewById(R.id.btn_save);
        btnSave.setOnClickListener(v -> saveDestination());
    }

    private void saveDestination() {
        String name        = etName.getText() != null ? etName.getText().toString().trim() : "";
        String country     = etCountry.getText() != null ? etCountry.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String imageUrl    = etImageUrl.getText() != null ? etImageUrl.getText().toString().trim() : "";
        String latStr      = etLatitude.getText() != null ? etLatitude.getText().toString().trim() : "";
        String lngStr      = etLongitude.getText() != null ? etLongitude.getText().toString().trim() : "";
        String category    = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String ratingStr   = etRating.getText() != null ? etRating.getText().toString().trim() : "";
        String season      = etSeason.getText() != null ? etSeason.getText().toString().trim() : "";

        if (name.isEmpty() || country.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir au moins le nom et le pays", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double lat = latStr.isEmpty() ? 0 : Double.parseDouble(latStr);
            double lng = lngStr.isEmpty() ? 0 : Double.parseDouble(lngStr);
            double rating = ratingStr.isEmpty() ? 0 : Double.parseDouble(ratingStr);

            progressBar.setVisibility(View.VISIBLE);

            // Création d'un ID numérique simple pour correspondre au modèle Destination
            int id = (int) (System.currentTimeMillis() / 1000);

            Destination destination = new Destination(
                    id,
                    name,
                    country,
                    description,
                    imageUrl,
                    lat,
                    lng,
                    category,
                    rating,
                    season
            );

            // Sauvegarde dans Realtime Database sous le noeud "destinations/id"
            mDatabase.child(String.valueOf(id)).setValue(destination)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Destination ajoutée sur Realtime DB !", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer des chiffres valides", Toast.LENGTH_SHORT).show();
        }
    }
}