package com.example.p2prentalapp.ui.auth;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.p2prentalapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
public class SettingsFragment extends Fragment {
    private ImageView btnBackSettings;
    private CardView cvChangePassword, cvDeleteAccount, cvPaymentMethods, cvPayoutDetails;
    private CardView cvContactUs, cvTerms, cvPrivacyPolicy;
    private Switch switchNotifications, switchDarkMode;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // 1. Initialize Views
        btnBackSettings = view.findViewById(R.id.btnBackSettings);
        cvChangePassword = view.findViewById(R.id.cvChangePassword);
        cvDeleteAccount = view.findViewById(R.id.cvDeleteAccount);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        cvPaymentMethods = view.findViewById(R.id.cvPaymentMethods);
        cvPayoutDetails = view.findViewById(R.id.cvPayoutDetails);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        cvContactUs = view.findViewById(R.id.cvContactUs);
        cvTerms = view.findViewById(R.id.cvTerms);
        cvPrivacyPolicy = view.findViewById(R.id.cvPrivacyPolicy);
        btnBackSettings.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
        String userRole = sharedPreferences.getString("UserRole", "renter");
        if (userRole.equals("renter")) {
            cvPayoutDetails.setVisibility(View.GONE);
        } else {
            cvPayoutDetails.setVisibility(View.VISIBLE);
        }
        // Dark Mode
        boolean isDarkMode = sharedPreferences.getBoolean("DarkMode", false);
        switchDarkMode.setChecked(isDarkMode);
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("DarkMode", isChecked);
            editor.apply();
            int mode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            if (AppCompatDelegate.getDefaultNightMode() != mode) {
                buttonView.postDelayed(() -> {
                    if (isAdded() && getActivity() != null) {
                        AppCompatDelegate.setDefaultNightMode(mode);
                    }
                }, 100);
            }
        });
        // Contact Us
        cvContactUs.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@p2prental.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Support: P2P Rental App");
            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        });
        // Terms & Conditions
        cvTerms.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=Terms+and+Conditions"));
            startActivity(browserIntent);
        });
        // Privacy Policy
        cvPrivacyPolicy.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=Privacy+Policy"));
            startActivity(browserIntent);
        });
        // Change Password
        cvChangePassword.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.settingsFragment) {
                navController.navigate(R.id.action_settingsFragment_to_changePasswordFragment);
            }
        });
        // Payment Methods
        cvPaymentMethods.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.settingsFragment) {
                navController.navigate(R.id.action_settingsFragment_to_paymentMethodsFragment);
            }
        });

        // Payout Details (Owners Only)
        cvPayoutDetails.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.settingsFragment) {
                navController.navigate(R.id.action_settingsFragment_to_payoutDetailsFragment);
            }
        });
        // Delete Account
        cvDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
        // Notifications Toggle
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(isChecked) showToast("Notifications Enabled");
            else showToast("Notifications Disabled");
        });
        return view;
    }
    // Delete Account popup
    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to permanently delete your account? You will lose all your data and bookings.")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user != null) {
                        user.delete().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(getContext(), "Account Deleted Successfully", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Error: Please login again to delete.", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void showToast(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }
}