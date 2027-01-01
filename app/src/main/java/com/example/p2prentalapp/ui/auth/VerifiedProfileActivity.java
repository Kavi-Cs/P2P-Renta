package com.example.p2prentalapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.p2prentalapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

// Firebase Imports
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class VerifiedProfileActivity extends AppCompatActivity {
    private TextView tvFullName, tvIdNumber, tvAddress;
    private TextInputEditText etPhoneNumber;
    private MaterialButton btnSaveProfile;
    private boolean isMyOwnProfile = true;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verified_profile);
        // Firebase Initialize
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            userRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        }
        tvFullName = findViewById(R.id.tvFullName);
        tvIdNumber = findViewById(R.id.tvIdNumber);
        tvAddress = findViewById(R.id.tvAddress);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        Intent intent = getIntent();
        if (intent != null) {
            isMyOwnProfile = intent.getBooleanExtra("IS_MY_PROFILE", true);
            String name = intent.getStringExtra("EXTRA_NAME");
            String idNum = intent.getStringExtra("EXTRA_ID_NUM");
            String address = intent.getStringExtra("EXTRA_ADDRESS");
            if (name != null) tvFullName.setText(name);
            if (idNum != null) tvIdNumber.setText(idNum);
            if (address != null) tvAddress.setText(address);
        }
        if (isMyOwnProfile) {
            etPhoneNumber.setEnabled(true);
            btnSaveProfile.setVisibility(View.VISIBLE);
        } else {
            etPhoneNumber.setEnabled(false);
            btnSaveProfile.setVisibility(View.GONE);
            String phone = intent.getStringExtra("EXTRA_PHONE");
            if (phone != null) etPhoneNumber.setText(phone);
        }
        // 4. Save Button Click Event
        btnSaveProfile.setOnClickListener(v -> {
            String phone = etPhoneNumber.getText().toString().trim();
            String name = tvFullName.getText().toString();
            String idNum = tvIdNumber.getText().toString();
            String address = tvAddress.getText().toString();
            if (phone.isEmpty() || phone.length() < 9) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentUser != null) {
                saveVerifiedDataToFirebase(name, idNum, address, phone);
            } else {
                Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveVerifiedDataToFirebase(String name, String idNum, String address, String phone) {
        // button Disable
        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving...");
        HashMap<String, Object> verifiedData = new HashMap<>();
        verifiedData.put("fullName", name);
        verifiedData.put("idNumber", idNum);
        verifiedData.put("address", address);
        verifiedData.put("phoneNumber", phone);
        verifiedData.put("isVerified", true);
        userRef.updateChildren(verifiedData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile Verified & Saved Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSaveProfile.setEnabled(true);
                    btnSaveProfile.setText("Save & Verify Profile");
                    Toast.makeText(this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}