package com.example.p2prentalapp;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationPickerActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private Button btnConfirmLocation;
    private TextView tvLocationDetails;
    private SearchView svLocation;
    private LatLng selectedLatLng = null;
    private String selectedLocationName = "Selected Area";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_picker);

        btnConfirmLocation = findViewById(R.id.btnConfirmLocation);
        tvLocationDetails = findViewById(R.id.tvLocationDetails);
        svLocation = findViewById(R.id.svLocation);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        // Search Bar Setup
        svLocation.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchLocation(query);
                return false;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
        // Confirm Button Click
        btnConfirmLocation.setOnClickListener(v -> {
            if (selectedLatLng != null) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("latitude", selectedLatLng.latitude);
                resultIntent.putExtra("longitude", selectedLatLng.longitude);
                resultIntent.putExtra("locationName", selectedLocationName);

                setResult(RESULT_OK, resultIntent);
                finish(); // Close activity
            } else {
                Toast.makeText(this, "Please select a location first!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Default view: Sri Lanka
        LatLng sriLanka = new LatLng(7.8731, 80.7718);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sriLanka, 7f));

        mMap.setOnMapClickListener(latLng -> {
            placeMarkerAndGetDetails(latLng);
        });
    }
    private void searchLocation(String locationName) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(locationName, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());

                placeMarkerAndGetDetails(latLng);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f));
            } else {
                Toast.makeText(this, "Location not found! Try another name.", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Search failed. Check your internet.", Toast.LENGTH_SHORT).show();
        }
    }
    private void placeMarkerAndGetDetails(LatLng latLng) {
        if (mMap != null) {
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
            selectedLatLng = latLng;
            getLocationName(latLng);
            btnConfirmLocation.setEnabled(true);
        }
    }
    private void getLocationName(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                String city = address.getLocality();
                String subLocality = address.getSubLocality();

                if (subLocality != null) {
                    selectedLocationName = subLocality;
                } else if (city != null) {
                    selectedLocationName = city;
                } else {
                    selectedLocationName = "Selected Area";
                }
                tvLocationDetails.setText("📍 " + selectedLocationName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            selectedLocationName = "Unknown Area";
            tvLocationDetails.setText("📍 Location Selected");
        }
    }
}