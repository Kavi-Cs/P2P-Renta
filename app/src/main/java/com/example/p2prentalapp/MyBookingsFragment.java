package com.example.p2prentalapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsFragment extends Fragment {
    private RecyclerView rvMyBookings;
    private LinearLayout layoutEmptyState;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private Booking pendingBookingUpload;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_bookings, container, false);
        rvMyBookings = view.findViewById(R.id.rvMyBookings);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        rvMyBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingList = new ArrayList<>();
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null && pendingBookingUpload != null) {
                            uploadSlipToFirebase(imageUri, pendingBookingUpload);
                        }
                    }
                }
        );
        bookingAdapter = new BookingAdapter(getContext(), bookingList, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onUploadSlipClick(Booking booking, int position) {
                pendingBookingUpload = booking;
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                pickImageLauncher.launch(intent);
            }
            @Override
            public void onViewSlipClick(String slipUrl) {
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(slipUrl));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Cannot open slip", Toast.LENGTH_SHORT).show();
                }
            }
        });

        rvMyBookings.setAdapter(bookingAdapter);
        loadMyBookings();

        return view;
    }
    private void uploadSlipToFirebase(Uri imageUri, Booking booking) {
        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Uploading Payment Slip...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        String fileName = booking.getBookingId() + "_" + System.currentTimeMillis() + ".jpg";
        StorageReference storageRef = FirebaseStorage.getInstance().getReference("payment_slips").child(fileName);
        storageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                db.collection("Bookings").document(booking.getBookingId())
                        .update("paymentSlipUrl", downloadUrl)
                        .addOnSuccessListener(aVoid -> {
                            progressDialog.dismiss();
                            Toast.makeText(getContext(), "Slip Uploaded Successfully!", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            progressDialog.dismiss();
                            Toast.makeText(getContext(), "Failed to update Database.", Toast.LENGTH_SHORT).show();
                        });
            }).addOnFailureListener(e -> {
                progressDialog.dismiss();
                Toast.makeText(getContext(), "Failed to get URL.", Toast.LENGTH_SHORT).show();
            });
        }).addOnFailureListener(e -> {
            progressDialog.dismiss();
            Toast.makeText(getContext(), "Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
    private void loadMyBookings() {
        String currentUserId = (firebaseAuth.getCurrentUser() != null) ? firebaseAuth.getCurrentUser().getUid() : "";

        if (currentUserId.isEmpty()) return;
        db.collection("Bookings")
                .whereEqualTo("renterId", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Error loading bookings", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                    if (value != null) {
                        bookingList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Booking booking = doc.toObject(Booking.class);
                            if (booking != null) {
                                booking.setBookingId(doc.getId());
                                bookingList.add(booking);
                            }
                        }
                        if (bookingList.isEmpty()) {
                            rvMyBookings.setVisibility(View.GONE);
                            layoutEmptyState.setVisibility(View.VISIBLE);
                        } else {
                            rvMyBookings.setVisibility(View.VISIBLE);
                            layoutEmptyState.setVisibility(View.GONE);
                            bookingAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }
}