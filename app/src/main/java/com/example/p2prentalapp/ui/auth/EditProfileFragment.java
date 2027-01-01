package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.p2prentalapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class EditProfileFragment extends Fragment {

    private TextInputEditText etEditName, etEditEmail;
    private TextView tvLockedFullName, tvLockedIdNum, tvLockedPhone, tvLockedAddress;
    private MaterialButton btnUpdateProfile;
    private DatabaseReference userRef;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);
        etEditName = view.findViewById(R.id.etEditName);
        etEditEmail = view.findViewById(R.id.etEditEmail);
        tvLockedFullName = view.findViewById(R.id.tvLockedFullName);
        tvLockedIdNum = view.findViewById(R.id.tvLockedIdNum);
        tvLockedPhone = view.findViewById(R.id.tvLockedPhone);
        tvLockedAddress = view.findViewById(R.id.tvLockedAddress);
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            userRef = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
            loadUserData();
        }
        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        return view;
    }

    private void loadUserData() {
        userRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                //  Editable Data
                String name = snapshot.child("name").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);
                if (name != null) etEditName.setText(name);
                if (email != null) etEditEmail.setText(email);
                // Locked Data (From ID Verification)
                String fullName = snapshot.child("fullName").getValue(String.class);
                String idNum = snapshot.child("idNumber").getValue(String.class);
                String phone = snapshot.child("phoneNumber").getValue(String.class);
                String address = snapshot.child("address").getValue(String.class);
                tvLockedFullName.setText(fullName != null ? fullName : "Not Verified Yet");
                tvLockedIdNum.setText(idNum != null ? idNum : "N/A");
                tvLockedPhone.setText(phone != null ? phone : "N/A");
                tvLockedAddress.setText(address != null ? address : "N/A");
            }
        });
    }
    private void updateProfile() {
        String newName = etEditName.getText().toString().trim();
        String newEmail = etEditEmail.getText().toString().trim();
        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(getContext(), "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        btnUpdateProfile.setEnabled(false);
        btnUpdateProfile.setText("Updating...");
        HashMap<String, Object> updates = new HashMap<>();
        updates.put("name", newName);
        updates.put("email", newEmail);
        userRef.updateChildren(updates).addOnSuccessListener(aVoid -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Profile Updated!", Toast.LENGTH_SHORT).show();
                btnUpdateProfile.setEnabled(true);
                btnUpdateProfile.setText("Save Changes");
            }
        }).addOnFailureListener(e -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                btnUpdateProfile.setEnabled(true);
                btnUpdateProfile.setText("Save Changes");
            }
        });
    }
}