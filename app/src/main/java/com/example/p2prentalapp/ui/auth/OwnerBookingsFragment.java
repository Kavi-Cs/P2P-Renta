package com.example.p2prentalapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class OwnerBookingsFragment extends Fragment {

    private RecyclerView rvOwnerBookings;
    private LinearLayout layoutEmptyState;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;

    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_bookings, container, false);
        rvOwnerBookings = view.findViewById(R.id.rvMyBookings);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        rvOwnerBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingList = new ArrayList<>();
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        bookingAdapter = new BookingAdapter(getContext(), bookingList, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onUploadSlipClick(Booking booking, int position) {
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
        rvOwnerBookings.setAdapter(bookingAdapter);
        loadOwnerBookings();
        return view;
    }
    private void loadOwnerBookings() {
        String currentUserId = (firebaseAuth.getCurrentUser() != null) ? firebaseAuth.getCurrentUser().getUid() : "";
        if (currentUserId.isEmpty()) return;
        db.collection("Bookings")
                .whereEqualTo("ownerId", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Error loading owner bookings", Toast.LENGTH_SHORT).show();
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
                            rvOwnerBookings.setVisibility(View.GONE);
                            layoutEmptyState.setVisibility(View.VISIBLE);
                        } else {
                            rvOwnerBookings.setVisibility(View.VISIBLE);
                            layoutEmptyState.setVisibility(View.GONE);
                            bookingAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }
}