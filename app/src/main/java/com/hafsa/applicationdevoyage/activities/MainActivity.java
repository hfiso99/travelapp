package com.hafsa.applicationdevoyage.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.adapters.DestinationAdapter;
import com.hafsa.applicationdevoyage.models.Destination;
import com.hafsa.applicationdevoyage.models.DestinationRepository;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DestinationAdapter adapter;
    private DestinationRepository repository;
    private FusedLocationProviderClient fusedLocationClient;
    private ProgressBar progressBar;
    private ChipGroup chipGroup;
    private FirebaseAuth mAuth;
    private TextView tvGreeting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mAuth = FirebaseAuth.getInstance();
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        boolean isDemoMode = prefs.getBoolean("isDemoMode", false);

        if (mAuth.getCurrentUser() == null && !isDemoMode) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // Initialisation Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        tvGreeting = findViewById(R.id.tv_greeting);
        updateGreeting();

        repository = DestinationRepository.getInstance(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        progressBar = findViewById(R.id.progress_bar);
        chipGroup = findViewById(R.id.chip_group_categories);

        // Configuration RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recycler_destinations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DestinationAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(destination -> {
            Intent intent = new Intent(MainActivity.this, DestinationDetailActivity.class);
            intent.putExtra("destination_id", destination.getId());
            startActivity(intent);
        });

        // Recherche
        EditText etSearch = findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.updateList(repository.search(s.toString()));
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Filtres
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            String category = "Tout";
            if (id == R.id.chip_city) category = "Ville";
            else if (id == R.id.chip_beach) category = "Plage";
            else if (id == R.id.chip_mountain) category = "Montagne";
            else if (id == R.id.chip_desert) category = "Désert";
            adapter.updateList(repository.filterByCategory(category));
        });

        // Configuration Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.btn_logout) {
                mAuth.signOut();
                prefs.edit().putBoolean("isDemoMode", false).apply();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
                return true;
            } else if (id == R.id.btn_add_destination) {
                startActivity(new Intent(MainActivity.this, AddDestinationActivity.class));
                return true;
            } else if (id == R.id.btn_map) {
                startActivity(new Intent(MainActivity.this, MapActivity.class));
                return true;
            }
            return false;
        });

        findViewById(R.id.fab_ai).setOnClickListener(v -> 
            startActivity(new Intent(this, ChatBotActivity.class)));

        chargerDonnees();
    }

    private void updateGreeting() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            tvGreeting.setText(getString(R.string.greeting_user, user.getDisplayName()));
        } else {
            tvGreeting.setText(getString(R.string.greeting_default));
        }
    }

    private void chargerDonnees() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        repository.refreshData(new DestinationRepository.DataCallback() {
            @Override
            public void onDataLoaded(List<Destination> destinations) {
                runOnUiThread(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    adapter.updateList(destinations);
                });
            }

            @Override
            public void onError(Exception e) {
                runOnUiThread(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Erreur de chargement : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    adapter.updateList(repository.getAll());
                });
            }
        });
    }
}
