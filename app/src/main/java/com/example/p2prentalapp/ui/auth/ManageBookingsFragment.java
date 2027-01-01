package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.Booking;
import com.example.p2prentalapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ManageBookingsFragment extends Fragment {

    private ImageView btnBackManageBookings;
    private RecyclerView rvManageBookings;
    private LinearLayout layoutEmptyBookings;

    private BookingRequestAdapter adapter;
    private List<Booking> bookingList;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_bookings, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        initViews(view);
        setupRecyclerView();
        fetchBookings();

        btnBackManageBookings.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        return view;
    }

    private void initViews(View view) {
        btnBackManageBookings = view.findViewById(R.id.btnBackManageBookings);
        rvManageBookings = view.findViewById(R.id.rvManageBookings);
        layoutEmptyBookings = view.findViewById(R.id.layoutEmptyBookings);
    }

    private void setupRecyclerView() {
        bookingList = new ArrayList<>();
        adapter = new BookingRequestAdapter(requireContext(), bookingList);
        rvManageBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvManageBookings.setAdapter(adapter);
    }

    private void fetchBookings() {
        if (mAuth.getCurrentUser() == null) return;

        String currentOwnerId = mAuth.getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("ownerId", currentOwnerId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking != null) {
                            booking.setBookingId(doc.getId());
                            bookingList.add(booking);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    if (bookingList.isEmpty()) {
                        rvManageBookings.setVisibility(View.GONE);
                        layoutEmptyBookings.setVisibility(View.VISIBLE);
                    } else {
                        rvManageBookings.setVisibility(View.VISIBLE);
                        layoutEmptyBookings.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Failed to load bookings", Toast.LENGTH_SHORT).show();
                    Log.e("ManageBookings", "Error fetching bookings", e);
                });
    }
}