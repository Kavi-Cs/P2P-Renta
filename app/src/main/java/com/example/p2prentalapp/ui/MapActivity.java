package com.example.p2prentalapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private double latitude;
    private double longitude;
    private String locationName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        // Item Detail and location details
        latitude = getIntent().getDoubleExtra("latitude", 6.5224); // Default: Matugama
        longitude = getIntent().getDoubleExtra("longitude", 80.1145);
        locationName = getIntent().getStringExtra("location_name");
        if (locationName == null) locationName = "Owner's Location";
        // Map loading
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // location marker
        LatLng ownerLocation = new LatLng(latitude, longitude);
        mMap.addMarker(new MarkerOptions().position(ownerLocation).title(locationName));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ownerLocation, 15f)); // 15f කියන්නේ හොඳට පේන Zoom මට්ටමක්
    }
}