package com.example.p2prentalapp.ui.auth;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.p2prentalapp.R;
import com.example.p2prentalapp.LocationPickerActivity; // 📍 Import සාර්ථකව සිදු කර ඇත
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
public class AddItemFragment extends Fragment {
    private ImageView btnBackAdd, ivItemImage;
    private CardView cvImageUpload;
    private TextInputEditText etItemName, etCategory, etDescription, etDailyRate;
    private Button btnSaveItem, btnPickLocation;
    private TextView tvSelectedLocation;

    private Uri selectedImageUri = null;

    // Map Location Variables
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;
    private String selectedLocationName = "";

    // Firebase Variables
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private ProgressDialog progressDialog;

    private boolean isEditMode = false;
    private String existingItemId = "";
    private String existingImageString = "";
    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivItemImage.setImageURI(uri);
                    ivItemImage.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
                    ivItemImage.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
                    ivItemImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
            });
    private final ActivityResultLauncher<Intent> mapLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedLatitude = result.getData().getDoubleExtra("latitude", 0.0);
                    selectedLongitude = result.getData().getDoubleExtra("longitude", 0.0);
                    selectedLocationName = result.getData().getStringExtra("locationName");
                    tvSelectedLocation.setText("📍 " + selectedLocationName);
                    tvSelectedLocation.setTextColor(Color.parseColor("#28A745")); // Change color to green
                }
            }
    );
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_item, container, false);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        initViews(view);
        setupListeners();
        checkAndSetupEditMode();
        return view;
    }
    private void initViews(View view) {
        btnBackAdd = view.findViewById(R.id.btnBackAdd);
        cvImageUpload = view.findViewById(R.id.cvImageUpload);
        ivItemImage = view.findViewById(R.id.ivItemImage);
        etItemName = view.findViewById(R.id.etItemName);
        etCategory = view.findViewById(R.id.etCategory);
        etDescription = view.findViewById(R.id.etDescription);
        etDailyRate = view.findViewById(R.id.etDailyRate);
        btnSaveItem = view.findViewById(R.id.btnSaveItem);
        btnPickLocation = view.findViewById(R.id.btnPickLocation);
        tvSelectedLocation = view.findViewById(R.id.tvSelectedLocation);
        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setCancelable(false);
    }
    private void setupListeners() {
        btnBackAdd.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());
        cvImageUpload.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnSaveItem.setOnClickListener(v -> validateAndSaveData());
        btnPickLocation.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LocationPickerActivity.class);
            mapLauncher.launch(intent);
        });
    }
    private void checkAndSetupEditMode() {
        Bundle bundle = getArguments();
        if (bundle != null && bundle.getBoolean("isEditMode", false)) {
            isEditMode = true;
            existingItemId = bundle.getString("itemId");
            existingImageString = bundle.getString("imageUrl");
            etItemName.setText(bundle.getString("name"));
            etCategory.setText(bundle.getString("category"));
            etDescription.setText(bundle.getString("description"));
            etDailyRate.setText(String.valueOf(bundle.getDouble("dailyRate")));
            selectedLatitude = bundle.getDouble("latitude", 0.0);
            selectedLongitude = bundle.getDouble("longitude", 0.0);
            selectedLocationName = bundle.getString("location", "");

            if (!selectedLocationName.isEmpty() && selectedLatitude != 0.0) {
                tvSelectedLocation.setText("📍 " + selectedLocationName);
                tvSelectedLocation.setTextColor(Color.parseColor("#28A745"));
            }
            btnSaveItem.setText("Update Item");
            progressDialog.setMessage("Updating item...");
            if (existingImageString != null && !existingImageString.isEmpty()) {
                try {
                    byte[] decodedString = Base64.decode(existingImageString, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    ivItemImage.setImageBitmap(decodedByte);

                    ivItemImage.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
                    ivItemImage.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
                    ivItemImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {
            progressDialog.setMessage("Saving item...");
        }
    }
    private void validateAndSaveData() {
        String name = etItemName.getText() != null ? etItemName.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String rateStr = etDailyRate.getText() != null ? etDailyRate.getText().toString().trim() : "";
        if (!isEditMode && selectedImageUri == null) {
            Toast.makeText(requireContext(), "Please select an image!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(category) ||
                TextUtils.isEmpty(description) || TextUtils.isEmpty(rateStr)) {
            Toast.makeText(requireContext(), "Please fill all details!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedLatitude == 0.0 || selectedLongitude == 0.0 || selectedLocationName.isEmpty()) {
            Toast.makeText(requireContext(), "Please pick a real location on the map!", Toast.LENGTH_SHORT).show();
            return;
        }
        processImageAndSaveData(name, category, description, rateStr);
    }
    private String encodeImageToBase64(Uri imageUri) {
        try {
            InputStream imageStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap selectedImage = BitmapFactory.decodeStream(imageStream);

            int maxWidth = 600;
            int maxHeight = (int) ((float) maxWidth / selectedImage.getWidth() * selectedImage.getHeight());
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(selectedImage, maxWidth, maxHeight, true);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos);
            byte[] imageBytes = baos.toByteArray();

            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void processImageAndSaveData(String name, String category, String description, String rateStr) {
        progressDialog.show();

        if (selectedImageUri != null) {
            String base64ImageString = encodeImageToBase64(selectedImageUri);
            if (base64ImageString != null) {
                saveItemToFirestore(name, category, description, rateStr, base64ImageString);
            } else {
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Failed to process image", Toast.LENGTH_SHORT).show();
            }
        } else {
            saveItemToFirestore(name, category, description, rateStr, existingImageString);
        }
    }
    private void saveItemToFirestore(String name, String category, String description, String rateStr, String imageString) {
        String ownerId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "unknown_owner";

        Map<String, Object> itemMap = new HashMap<>();
        itemMap.put("name", name);
        itemMap.put("category", category);
        itemMap.put("description", description);
        itemMap.put("dailyRate", Double.parseDouble(rateStr));
        itemMap.put("imageUrl", imageString);
        itemMap.put("location", selectedLocationName);
        itemMap.put("latitude", selectedLatitude);
        itemMap.put("longitude", selectedLongitude);

        if (isEditMode) {
            db.collection("Items").document(existingItemId)
                    .update(itemMap)
                    .addOnSuccessListener(aVoid -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Item updated successfully!", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Failed to update item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            String itemId = db.collection("Items").document().getId();
            itemMap.put("itemId", itemId);
            itemMap.put("ownerId", ownerId);
            itemMap.put("status", "Available");
            itemMap.put("rating", "0.0");
            itemMap.put("timestamp", FieldValue.serverTimestamp());
            db.collection("Items").document(itemId)
                    .set(itemMap)
                    .addOnSuccessListener(aVoid -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Item added successfully!", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Failed to save item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}