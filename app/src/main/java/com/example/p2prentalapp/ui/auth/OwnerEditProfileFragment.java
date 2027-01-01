package com.example.p2prentalapp.ui.auth; // 🔥 මෙන්න මේ auth කෑල්ල තමයි කලින් මිස් වෙලා තිබුණේ

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.p2prentalapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class OwnerEditProfileFragment extends Fragment {

    private TextInputEditText etFullName, etPhoneNumber, etNIC, etAddress, etBankName, etBankAccount;
    private MaterialButton btnSaveProfile;
    private MaterialCardView layoutVerifiedBadge;
    private ImageView ivOwnerProfileImage;
    private FloatingActionButton fabOwnerEditImage;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private StorageReference storageReference;
    private String currentOwnerId;
    private Uri imageUri;

    public OwnerEditProfileFragment() {
    }

    // photo choose on gallery
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    ivOwnerProfileImage.setImageURI(imageUri);
                    uploadProfileImage();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_edit_profile, container, false);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference("ProfileImages");
        if (mAuth.getCurrentUser() != null) {
            currentOwnerId = mAuth.getCurrentUser().getUid();
        }
        // Views Initialize
        etFullName = view.findViewById(R.id.etOwnerFullName);
        etPhoneNumber = view.findViewById(R.id.etOwnerPhoneNumber);
        etNIC = view.findViewById(R.id.etOwnerNIC);
        etAddress = view.findViewById(R.id.etOwnerAddress);
        etBankName = view.findViewById(R.id.etOwnerBankName);
        etBankAccount = view.findViewById(R.id.etOwnerBankAccount);
        btnSaveProfile = view.findViewById(R.id.btnSaveOwnerProfile);
        layoutVerifiedBadge = view.findViewById(R.id.layoutOwnerVerifiedBadge);
        ivOwnerProfileImage = view.findViewById(R.id.ivOwnerProfileImage);
        fabOwnerEditImage = view.findViewById(R.id.fabOwnerEditImage);
        loadOwnerProfile();
        btnSaveProfile.setOnClickListener(v -> saveOwnerProfile());
        fabOwnerEditImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            pickImageLauncher.launch(intent);
        });

        return view;
    }

    private void loadOwnerProfile() {
        if (currentOwnerId == null) return;

        db.collection("Users").document(currentOwnerId)
                .addSnapshotListener((documentSnapshot, error) -> {
                    if (error != null) return;

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        etFullName.setText(documentSnapshot.getString("fullName"));
                        etPhoneNumber.setText(documentSnapshot.getString("phone"));
                        etNIC.setText(documentSnapshot.getString("nic"));
                        etAddress.setText(documentSnapshot.getString("address"));
                        etBankName.setText(documentSnapshot.getString("bankName"));
                        etBankAccount.setText(documentSnapshot.getString("bankAccount"));
                        String profileImageUrl = documentSnapshot.getString("profileImage");
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            if (getContext() != null) {
                                Glide.with(getContext()).load(profileImageUrl).into(ivOwnerProfileImage);
                            }
                        }
                        Boolean isVerified = documentSnapshot.getBoolean("isVerified");
                        if (isVerified != null && isVerified) {
                            layoutVerifiedBadge.setVisibility(View.VISIBLE);
                        } else {
                            layoutVerifiedBadge.setVisibility(View.GONE);
                        }
                    }
                });
    }

    // Method to add photo for firebase
    private void uploadProfileImage() {
        if (imageUri != null && currentOwnerId != null) {
            ProgressDialog progressDialog = new ProgressDialog(getContext());
            progressDialog.setMessage("Uploading Image...");
            progressDialog.show();
            StorageReference fileRef = storageReference.child(currentOwnerId + ".jpg");
            fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                db.collection("Users").document(currentOwnerId)
                        .update("profileImage", downloadUrl)
                        .addOnSuccessListener(aVoid -> {
                            progressDialog.dismiss();
                            Toast.makeText(getContext(), "Profile Image Updated!", Toast.LENGTH_SHORT).show();
                        });
            })).addOnFailureListener(e -> {
                progressDialog.dismiss();
                Toast.makeText(getContext(), "Failed to upload image", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void saveOwnerProfile() {
        if (currentOwnerId == null) return;
        String name = etFullName.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String nic = etNIC.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String bankName = etBankName.getText().toString().trim();
        String bankAcc = etBankAccount.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            Toast.makeText(getContext(), "Name and Phone are required!", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> ownerMap = new HashMap<>();
        ownerMap.put("fullName", name);
        ownerMap.put("phone", phone);
        ownerMap.put("nic", nic);
        ownerMap.put("address", address);
        ownerMap.put("bankName", bankName);
        ownerMap.put("bankAccount", bankAcc);
        ownerMap.put("userType", "Owner");

        db.collection("Users").document(currentOwnerId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && !task.getResult().contains("isVerified")) {
                ownerMap.put("isVerified", false);
            }
            db.collection("Users").document(currentOwnerId)
                    .update(ownerMap)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Owner Profile Updated!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> {
                        db.collection("Users").document(currentOwnerId).set(ownerMap);
                        Toast.makeText(getContext(), "Owner Profile Saved!", Toast.LENGTH_SHORT).show();
                    });
        });
    }
}