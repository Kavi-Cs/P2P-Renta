package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.R;
import com.example.p2prentalapp.ui.OwnerListingAdapter;
import com.example.p2prentalapp.ui.RentalItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OwnerDashboardFragment extends Fragment {
    private FloatingActionButton fabAddItem;
    private RecyclerView rvOwnerListings;
    private TextView tvEmptyState;
    private ImageView btnOwnerSettings;
    private ImageView btnOwnerProfile;
    private ImageView btnOwnerChatInbox;
    private CardView cardActiveBookings;
    private TextView tvTotalEarnings;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private List<RentalItem> ownerItemsList;
    private ListenerRegistration earningsListener;
    private long lastClickTime = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_dashboard, container, false);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        fabAddItem = view.findViewById(R.id.fabAddItem);
        rvOwnerListings = view.findViewById(R.id.rvOwnerListings);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        btnOwnerSettings = view.findViewById(R.id.btnOwnerSettings);
        btnOwnerProfile = view.findViewById(R.id.btnOwnerProfile);
        btnOwnerChatInbox = view.findViewById(R.id.btnOwnerChatInbox);
        cardActiveBookings = view.findViewById(R.id.cardActiveBookings);
        tvTotalEarnings = view.findViewById(R.id.tvTotalEarnings);

        rvOwnerListings.setLayoutManager(new LinearLayoutManager(getContext()));
        ownerItemsList = new ArrayList<>();
        View.OnClickListener safeNavListener = v -> {
            if (System.currentTimeMillis() - lastClickTime < 1000) return;
            lastClickTime = System.currentTimeMillis();

            NavController navController = NavHostFragment.findNavController(this);
            if (navController.getCurrentDestination() == null || navController.getCurrentDestination().getId() != R.id.ownerDashboardFragment) {
                return;
            }

            try {
                int id = v.getId();
                if (id == R.id.fabAddItem) {
                    navController.navigate(R.id.action_ownerDashboardFragment_to_addItemFragment);
                } else if (id == R.id.btnOwnerSettings) {
                    navController.navigate(R.id.action_ownerDashboardFragment_to_settingsFragment);
                } else if (id == R.id.btnOwnerProfile) {
                    navController.navigate(R.id.action_ownerDashboardFragment_to_ownerEditProfileFragment);
                } else if (id == R.id.cardActiveBookings) {
                    navController.navigate(R.id.action_ownerDashboardFragment_to_manageBookingsFragment);
                } else if (id == R.id.btnOwnerChatInbox) {
                    navController.navigate(R.id.action_ownerDashboardFragment_to_chatInboxFragment);
                }
            } catch (Exception e) {
                Log.e("NavError", "Navigation failed", e);
                Toast.makeText(getContext(), "Nav Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        fabAddItem.setOnClickListener(safeNavListener);
        btnOwnerSettings.setOnClickListener(safeNavListener);
        btnOwnerProfile.setOnClickListener(safeNavListener);
        btnOwnerChatInbox.setOnClickListener(safeNavListener);
        cardActiveBookings.setOnClickListener(safeNavListener);

        checkIfListingsExist(false);
        fetchOwnerListings();
        calculateTotalEarnings();

        return view;
    }
    private void calculateTotalEarnings() {
        if (mAuth.getCurrentUser() == null) return;
        String currentOwnerId = mAuth.getCurrentUser().getUid();
        if (earningsListener != null) earningsListener.remove();
        earningsListener = db.collection("Bookings")
                .whereEqualTo("ownerId", currentOwnerId)
                .whereEqualTo("status", "Completed")
                .addSnapshotListener((value, error) -> {
                    if (!isAdded() || getContext() == null) return;
                    if (error != null) {
                        Log.e("OwnerDashboard", "Error fetching earnings", error);
                        return;
                    }
                    double totalEarnings = 0.0;
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Object priceObj = doc.getData().get("totalPrice");
                            if (priceObj instanceof Number) {
                                totalEarnings += ((Number) priceObj).doubleValue();
                            } else if (priceObj instanceof String) {
                                String priceStr = (String) priceObj;
                                String numericStr = priceStr.replaceAll("[^\\d.]", "");
                                try {
                                    if (!numericStr.isEmpty()) {
                                        totalEarnings += Double.parseDouble(numericStr);
                                    }
                                } catch (NumberFormatException e) {
                                    Log.e("OwnerDashboard", "Error parsing price string: " + priceStr);
                                }
                            }
                        }
                    }
                    if (tvTotalEarnings != null) {
                        tvTotalEarnings.setText(String.format("LKR %,.2f", totalEarnings));
                    }
                });
    }
    private void fetchOwnerListings() {
        if (mAuth.getCurrentUser() == null) return;
        String currentOwnerId = mAuth.getCurrentUser().getUid();
        db.collection("Items")
                .whereEqualTo("ownerId", currentOwnerId)
                .get()
                .addOnCompleteListener(task -> {
                    if (!isAdded() || getContext() == null) return;
                    if (task.isSuccessful()) {
                        ownerItemsList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            RentalItem item = document.toObject(RentalItem.class);
                            ownerItemsList.add(item);
                        }
                        if (!ownerItemsList.isEmpty()) {
                            checkIfListingsExist(true);
                            OwnerListingAdapter adapter = new OwnerListingAdapter(getContext(), ownerItemsList);
                            rvOwnerListings.setAdapter(adapter);
                        } else {
                            checkIfListingsExist(false);
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to load listings", Toast.LENGTH_SHORT).show();
                        Log.e("OwnerDashboard", "Error getting documents: ", task.getException());
                    }
                });
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (earningsListener != null) {
            earningsListener.remove();
        }
    }
    private void checkIfListingsExist(boolean hasItems) {
        if (hasItems) {
            rvOwnerListings.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        } else {
            rvOwnerListings.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        }
    }
}