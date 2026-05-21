package com.hafsa.applicationdevoyage.models;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DestinationRepository {

    private static DestinationRepository instance;
    private final List<Destination> destinations = new ArrayList<>();
    private final DatabaseReference mDatabase;

    private DestinationRepository(Context context) {
        // Initialisation de Realtime Database
        mDatabase = FirebaseDatabase.getInstance().getReference("destinations");
    }

    public static DestinationRepository getInstance(Context context) {
        if (instance == null) instance = new DestinationRepository(context);
        return instance;
    }

    public interface DataCallback {
        void onDataLoaded(List<Destination> destinations);
        void onError(Exception e);
    }

    public void refreshData(DataCallback callback) {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                destinations.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Destination d = postSnapshot.getValue(Destination.class);
                    if (d != null) {
                        destinations.add(d);
                    }
                }
                Log.d("Repository", "Chargement Realtime DB réussi : " + destinations.size() + " destinations.");
                callback.onDataLoaded(destinations);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Repository", "Erreur Realtime DB : " + error.getMessage());
                callback.onError(error.toException());
            }
        });
    }

    public List<Destination> getAll() { return destinations; }

    public Destination getById(int id) {
        for (Destination d : destinations) if (d.getId() == id) return d;
        return null;
    }

    public List<Destination> search(String query) {
        List<Destination> result = new ArrayList<>();
        String q = query.toLowerCase();
        for (Destination d : destinations) {
            if (d.getName().toLowerCase().contains(q) || d.getCountry().toLowerCase().contains(q)) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Destination> filterByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("Tout")) return destinations;
        List<Destination> result = new ArrayList<>();
        for (Destination d : destinations) {
            if (d.getCategory() != null && d.getCategory().equalsIgnoreCase(category)) {
                result.add(d);
            }
        }
        return result;
    }
}