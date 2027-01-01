package com.example.p2prentalapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class ItemDetailFragment extends Fragment {
    private ImageView btnBack;
    private TextView tvItemName, tvItemPrice, tvItemDescription;
    private Button btnChatWithOwner, btnRentItem;
    private MaterialButton btnGetDirections;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private String renterName = "My Profile";
    private String itemId;
    private String ownerId;
    private String ownerName = "Owner";
    private String itemName;
    private Double itemPrice = 0.0;
    private Double itemLatitude = null;
    private Double itemLongitude = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_item_detail, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        btnBack = view.findViewById(R.id.btnBack);
        tvItemName = view.findViewById(R.id.tvItemName);
        tvItemPrice = view.findViewById(R.id.tvItemPrice);
        tvItemDescription = view.findViewById(R.id.tvItemDescription);
        btnChatWithOwner = view.findViewById(R.id.btnChatWithOwner);
        btnRentItem = view.findViewById(R.id.btnRentItem);
        btnGetDirections = view.findViewById(R.id.btnGetDirections);
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            if (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
                renterName = currentUser.getDisplayName();
            } else if (currentUser.getEmail() != null) {
                renterName = currentUser.getEmail().split("@")[0]; // Use email prefix if name is empty
            }
        }

        if (getArguments() != null) {
            itemId = getArguments().getString("itemId");
        }

        if (itemId != null) {
            loadItemDetails(itemId);
        } else {
            Toast.makeText(getContext(), "Item ID not found!", Toast.LENGTH_SHORT).show();
        }
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        btnGetDirections.setOnClickListener(v -> {
            if (itemLatitude != null && itemLongitude != null) {
                String uri = "google.navigation:q=" + itemLatitude + "," + itemLongitude;
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");
                if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("http://maps.google.com/maps?daddr=" + itemLatitude + "," + itemLongitude));
                    startActivity(browserIntent);
                }
            } else {
                Toast.makeText(getContext(), "Location not available.", Toast.LENGTH_SHORT).show();
            }
        });
        btnChatWithOwner.setOnClickListener(v -> {
            try {
                if (ownerId == null || ownerId.equals(currentUserId)) return;
                Bundle bundle = new Bundle();
                bundle.putString("receiverId", ownerId);
                bundle.putString("receiverName", ownerName);
                Navigation.findNavController(v).navigate(R.id.action_itemDetailFragment_to_chatFragment, bundle);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Error opening chat!", Toast.LENGTH_SHORT).show();
            }
        });

        btnRentItem.setOnClickListener(v -> showRentBottomSheet());

        return view;
    }
    private void showRentBottomSheet() {
        if (currentUserId == null || (ownerId != null && ownerId.equals(currentUserId))) return;
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialog);
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_rent, null);
        bottomSheetDialog.setContentView(sheetView);
        ImageView btnCloseSheet = sheetView.findViewById(R.id.btnCloseSheet);
        RelativeLayout layoutDateSelection = sheetView.findViewById(R.id.layoutDateSelection);
        TextView tvSheetDates = sheetView.findViewById(R.id.tvSheetDates);
        TextView tvDurationDays = sheetView.findViewById(R.id.tvDurationDays);
        TextView tvTotalCalculatedPrice = sheetView.findViewById(R.id.tvTotalCalculatedPrice);
        TextView tvRenterName = sheetView.findViewById(R.id.tvRenterName);
        TextView tvOwnerNameSheet = sheetView.findViewById(R.id.tvOwnerNameSheet);
        MaterialButton btnConfirmRent = sheetView.findViewById(R.id.btnConfirmRent);
        tvRenterName.setText(renterName);
        tvOwnerNameSheet.setText(ownerName);
        tvTotalCalculatedPrice.setText(String.format("Rs. %.2f", itemPrice));
        final int[] selectedDays = {0};
        final String[] selectedStartDate = {""};
        final String[] selectedEndDate = {""};
        btnCloseSheet.setOnClickListener(v -> bottomSheetDialog.dismiss());
        // Pro Calendar Date Picker
        layoutDateSelection.setOnClickListener(v -> {
            MaterialDatePicker<Pair<Long, Long>> dateRangePicker =
                    MaterialDatePicker.Builder.dateRangePicker()
                            .setTitleText("Select Rental Dates")
                            .build();
            dateRangePicker.addOnPositiveButtonClickListener(selection -> {
                Long startDate = selection.first;
                Long endDate = selection.second;

                if (startDate != null && endDate != null) {
                    SimpleDateFormat sdfDb = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat uiDayMonth = new SimpleDateFormat("dd", Locale.getDefault());
                    SimpleDateFormat uiFullDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                    sdfDb.setTimeZone(TimeZone.getTimeZone("UTC"));
                    uiDayMonth.setTimeZone(TimeZone.getTimeZone("UTC"));
                    uiFullDate.setTimeZone(TimeZone.getTimeZone("UTC"));

                    selectedStartDate[0] = sdfDb.format(new Date(startDate));
                    selectedEndDate[0] = sdfDb.format(new Date(endDate));

                    String startDay = uiDayMonth.format(new Date(startDate));
                    String endFullDate = uiFullDate.format(new Date(endDate));

                    // Display Text: "25 - 29 Jul 2026"
                    tvSheetDates.setText(startDay + " - " + endFullDate);

                    long msDiff = endDate - startDate;
                    int days = (int) TimeUnit.MILLISECONDS.toDays(msDiff);
                    if (days == 0) days = 1;
                    selectedDays[0] = days;
                    tvDurationDays.setText(days + (days == 1 ? " Day" : " Days"));
                    double total = days * itemPrice;
                    tvTotalCalculatedPrice.setText(String.format("Rs. %.2f", total));
                }
            });
            dateRangePicker.show(getParentFragmentManager(), "DATE_PICKER");
        });
        // 🟢 Create Booking
        btnConfirmRent.setOnClickListener(view -> {
            if (selectedDays[0] <= 0) {
                Toast.makeText(getContext(), "Please select rental dates", Toast.LENGTH_SHORT).show();
                return;
            }
            double finalPrice = selectedDays[0] * itemPrice;
            String bookingId = db.collection("Bookings").document().getId();
            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("bookingId", bookingId);
            bookingData.put("itemId", itemId);
            bookingData.put("itemName", itemName);
            bookingData.put("ownerId", ownerId);
            bookingData.put("renterId", currentUserId);
            bookingData.put("totalPrice", finalPrice);
            bookingData.put("durationDays", selectedDays[0]);
            bookingData.put("startDate", selectedStartDate[0]);
            bookingData.put("endDate", selectedEndDate[0]);
            bookingData.put("status", "Pending");
            bookingData.put("bookingDate", String.valueOf(System.currentTimeMillis()));
            db.collection("Bookings").document(bookingId)
                    .set(bookingData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Booking created!", Toast.LENGTH_SHORT).show();
                        btnRentItem.setText("Requested");
                        btnRentItem.setEnabled(false);
                        bottomSheetDialog.dismiss();
                    });
        });

        bottomSheetDialog.show();
    }
    private void loadItemDetails(String id) {
        db.collection("Items").document(id)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        itemName = document.getString("name");
                        ownerId = document.getString("ownerId");
                        Object rateObj = document.get("dailyRate") != null ? document.get("dailyRate") : document.get("price");
                        if (rateObj instanceof Number) itemPrice = ((Number) rateObj).doubleValue();
                        else if (rateObj instanceof String) try { itemPrice = Double.parseDouble((String) rateObj); } catch (Exception e) { itemPrice = 0.0; }

                        if (document.contains("latitude") && document.contains("longitude")) {
                            itemLatitude = document.getDouble("latitude");
                            itemLongitude = document.getDouble("longitude");
                            if (itemLatitude != null && itemLongitude != null) btnGetDirections.setVisibility(View.VISIBLE);
                        }
                        tvItemName.setText(itemName != null ? itemName : "Unknown");
                        tvItemPrice.setText(String.format("Rs. %.2f / day", itemPrice));

                        if (document.getString("ownerName") != null) ownerName = document.getString("ownerName");
                    }
                });
    }
}