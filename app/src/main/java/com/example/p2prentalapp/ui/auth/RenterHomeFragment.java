package com.example.p2prentalapp.ui.auth;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;       // Animation වලට අලුතෙන් දැම්මා
import android.view.animation.AnimationUtils;  // Animation වලට අලුතෙන් දැම්මා
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.R;
import com.example.p2prentalapp.ui.RentalAdapter;
import com.example.p2prentalapp.ui.RentalItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class RenterHomeFragment extends Fragment {
    private RecyclerView rvRentalItems;
    private RentalAdapter rentalAdapter;
    private List<RentalItem> allRentalItems;
    private List<RentalItem> filteredList;
    private FirebaseFirestore db;
    private CardView cvAllGear, cvVehicles, cvCamping;
    private TextView tvAllGear, tvVehicles, tvCamping;
    private TextView tvWelcomeBack, tvDiscoverGear; // Welcome back animation
    private FloatingActionButton fabAddItem;
    private CardView cvProfileBtn;
    private CardView btnFilter;
    private CardView btnRenterChatInbox;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_renter_home, container, false);
        db = FirebaseFirestore.getInstance();
        rvRentalItems = view.findViewById(R.id.rvRentalItems);
        rvRentalItems.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRentalItems.setHasFixedSize(true);
        allRentalItems = new ArrayList<>();
        filteredList = new ArrayList<>();
        rentalAdapter = new RentalAdapter(getContext(), filteredList);
        rvRentalItems.setAdapter(rentalAdapter);
        cvAllGear = view.findViewById(R.id.cvAllGear);
        cvVehicles = view.findViewById(R.id.cvVehicles);
        cvCamping = view.findViewById(R.id.cvCamping);
        tvAllGear = view.findViewById(R.id.tvAllGear);
        tvVehicles = view.findViewById(R.id.tvVehicles);
        tvCamping = view.findViewById(R.id.tvCamping);
        tvWelcomeBack = view.findViewById(R.id.tvWelcomeBack);
        tvDiscoverGear = view.findViewById(R.id.tvDiscoverGear);
        fabAddItem = view.findViewById(R.id.fabAddItem);
        cvProfileBtn = view.findViewById(R.id.cvProfileBtn);
        btnFilter = view.findViewById(R.id.btnFilter);
        btnRenterChatInbox = view.findViewById(R.id.btnRenterChatInbox);
        etSearch = view.findViewById(R.id.etSearch);
        if (tvWelcomeBack != null && tvDiscoverGear != null) {
            Animation animWelcome = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade);
            Animation animDiscover = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade);
            tvWelcomeBack.startAnimation(animWelcome);
            animDiscover.setStartOffset(150);
            tvDiscoverGear.startAnimation(animDiscover);
        }
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), TrustIntroActivity.class);
                startActivity(intent);
            });
        }
        if (cvProfileBtn != null) {
            cvProfileBtn.setOnClickListener(v -> {
                NavController navController = Navigation.findNavController(v);
                if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.renterHomeFragment) {
                    navController.navigate(R.id.action_renterHomeFragment_to_profileFragment);
                }
            });
        }
        if (btnRenterChatInbox != null) {
            btnRenterChatInbox.setOnClickListener(v -> {
                NavController navController = Navigation.findNavController(v);
                if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.renterHomeFragment) {
                    navController.navigate(R.id.action_renterHomeFragment_to_chatInboxFragment);
                }
            });
        }
        cvAllGear.setOnClickListener(v -> {
            updateCategoryUI(cvAllGear, tvAllGear);
            filterList("All");
        });
        cvVehicles.setOnClickListener(v -> {
            updateCategoryUI(cvVehicles, tvVehicles);
            filterList("Vehicles");
        });
        cvCamping.setOnClickListener(v -> {
            updateCategoryUI(cvCamping, tvCamping);
            filterList("Camping");
        });
        fabAddItem.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.renterHomeFragment) {
                navController.navigate(R.id.action_renterHomeFragment_to_addItemFragment);
            }
        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchItems(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        fetchRentalData();
        return view;
    }
    private void updateCategoryUI(CardView activeCard, TextView activeText) {
        cvAllGear.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
        tvAllGear.setTextColor(Color.parseColor("#475569"));
        cvVehicles.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
        tvVehicles.setTextColor(Color.parseColor("#475569"));
        cvCamping.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
        tvCamping.setTextColor(Color.parseColor("#475569"));
        activeCard.setCardBackgroundColor(Color.parseColor("#0F172A"));
        activeText.setTextColor(Color.parseColor("#FFFFFF"));
    }
    private void fetchRentalData() {
        db.collection("Items")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        allRentalItems.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            RentalItem item = document.toObject(RentalItem.class);
                            if (item != null) {
                                allRentalItems.add(item);
                            }
                        }
                        filterList("All");
                    } else {
                        if(getContext() != null) {
                            Toast.makeText(getContext(), "Failed to load items.", Toast.LENGTH_SHORT).show();
                            Log.e("RenterHome", "Error getting documents: ", task.getException());
                        }
                    }
                });
    }
    private void filterList(String category) {
        filteredList.clear();
        if (category.equals("All")) {
            filteredList.addAll(allRentalItems);
        } else {
            for (RentalItem item : allRentalItems) {
                if (item.getCategory() != null && item.getCategory().equalsIgnoreCase(category)) {
                    filteredList.add(item);
                }
            }
        }
        rentalAdapter.notifyDataSetChanged();
    }
    private void searchItems(String searchText) {
        filteredList.clear();
        if (searchText.isEmpty()) {
            filteredList.addAll(allRentalItems);
        } else {
            String lowerCaseSearch = searchText.toLowerCase();
            for (RentalItem item : allRentalItems) {
                if (item.getName() != null && item.getName().toLowerCase().contains(lowerCaseSearch)) {
                    filteredList.add(item);
                }
            }
        }
        rentalAdapter.notifyDataSetChanged();
    }
}