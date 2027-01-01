package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.p2prentalapp.R;

public class ProfileFragment extends Fragment {

    private CardView cvMyBookings, cvEditProfile, cvSettings;
    private LinearLayout llLogOut;
    private TextView tvUserName, tvUserEmail, tvVerifiedBadge;

    private FirebaseAuth firebaseAuth;
    private DatabaseReference databaseReference;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        cvMyBookings = view.findViewById(R.id.cvMyBookings);
        cvEditProfile = view.findViewById(R.id.cvEditProfile);
        llLogOut = view.findViewById(R.id.llLogOut);
        cvSettings = view.findViewById(R.id.cvSettings);

        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvVerifiedBadge = view.findViewById(R.id.tvVerifiedBadge); // verified badge

        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser != null) {
            tvUserEmail.setText(currentUser.getEmail());
            databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
            databaseReference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // set name
                        if (snapshot.hasChild("displayName")) {
                            String name = snapshot.child("displayName").getValue(String.class);
                            tvUserName.setText(name);
                        } else if (snapshot.hasChild("name")) {
                            String name = snapshot.child("name").getValue(String.class);
                            tvUserName.setText(name);
                        } else {
                            tvUserName.setText("User");
                        }
                        // 2. Verified
                        if (snapshot.hasChild("isVerified")) {
                            Boolean isVerified = snapshot.child("isVerified").getValue(Boolean.class);
                            if (isVerified != null && isVerified) {
                                tvVerifiedBadge.setVisibility(View.VISIBLE);
                            } else {
                                tvVerifiedBadge.setVisibility(View.GONE);
                            }
                        } else {
                            tvVerifiedBadge.setVisibility(View.GONE);
                        }
                    } else {
                        tvUserName.setText("User");
                        tvVerifiedBadge.setVisibility(View.GONE);
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
        cvSettings.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.profileFragment) {
                navController.navigate(R.id.action_profileFragment_to_settingsFragment);
            }
        });

        cvMyBookings.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.profileFragment) {
                navController.navigate(R.id.action_profileFragment_to_myBookingsFragment);
            }
        });

        cvEditProfile.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.profileFragment) {
                navController.navigate(R.id.action_profileFragment_to_editProfileFragment);
            }
        });
        llLogOut.setOnClickListener(v -> {
            firebaseAuth.signOut();
            Toast.makeText(getContext(), "Logged Out Successfully", Toast.LENGTH_SHORT).show();
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.profileFragment) {
                navController.navigate(R.id.action_profileFragment_to_loginFragment);
            }
        });
        return view;
    }
}