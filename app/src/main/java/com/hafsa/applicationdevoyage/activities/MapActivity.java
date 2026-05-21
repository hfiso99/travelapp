package com.hafsa.applicationdevoyage.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.models.Destination;
import com.hafsa.applicationdevoyage.models.DestinationRepository;

import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private int destinationId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Récupérer l'id si on vient du détail d'une destination
        destinationId = getIntent().getIntExtra("destination_id", -1);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        List<Destination> destinations = DestinationRepository.getInstance(this).getAll();

        // Ajouter un marqueur pour chaque destination
        for (Destination dest : destinations) {
            LatLng position = new LatLng(dest.getLatitude(), dest.getLongitude());
            mMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(dest.getName())
                    .snippet(dest.getCountry() + " — ⭐ " + dest.getRating()));
        }

        // Si on vient du détail → centrer sur cette destination
        if (destinationId != -1) {
            Destination dest = DestinationRepository.getInstance(this).getById(destinationId);
            if (dest != null) {
                LatLng position = new LatLng(dest.getLatitude(), dest.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 10f));
                Toast.makeText(this, dest.getName(), Toast.LENGTH_SHORT).show();
            }
        } else {
            // Sinon centrer sur le Maroc
            LatLng maroc = new LatLng(31.7917, -7.0926);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(maroc, 5f));
        }

        // Clic sur un marqueur → affiche le nom
        mMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return false;
        });
    }
}