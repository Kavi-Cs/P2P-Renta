package com.example.p2prentalapp.ui.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.p2prentalapp.R;
import com.example.p2prentalapp.data.repository.AuthRepository;
import com.example.p2prentalapp.databinding.FragmentLoginBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel authViewModel;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupListeners();
        observeViewModel();
    }
    private void setupListeners() {
        binding.btnLogin.setOnClickListener(v -> handleValidationAndLogin());

        binding.tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Forgot Password clicked!", Toast.LENGTH_SHORT).show();
        });

        binding.tvRegisterLink.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.loginFragment) {
                navController.navigate(R.id.action_loginFragment_to_registerFragment);
            }
        });
    }
    private void handleValidationAndLogin() {
        binding.etLoginEmail.setError(null);
        binding.etLoginPassword.setError(null);

        String email = binding.etLoginEmail.getText() != null ? binding.etLoginEmail.getText().toString().trim() : "";
        String password = binding.etLoginPassword.getText() != null ? binding.etLoginPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            binding.etLoginEmail.setError("Email address is required!");
            binding.etLoginEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etLoginEmail.setError("Please enter a valid email address!");
            binding.etLoginEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.etLoginPassword.setError("Password is required!");
            binding.etLoginPassword.requestFocus();
            return;
        }
        authViewModel.login(email, password);
    }
    private void observeViewModel() {
        authViewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state instanceof AuthRepository.AuthState.Loading) {
                setLoadingState(true);
            }
            else if (state instanceof AuthRepository.AuthState.Success) {
                setLoadingState(true);
                binding.btnLogin.setText("Fetching Profile...");
                fetchUserRoleAndNavigate();
            }
            else if (state instanceof AuthRepository.AuthState.Error) {
                setLoadingState(false);
                String errorMsg = ((AuthRepository.AuthState.Error) state).errorMessage;
                Snackbar.make(binding.getRoot(), errorMsg, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void fetchUserRoleAndNavigate() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());

            userRef.get().addOnCompleteListener(task -> {
                if (!isAdded()) return;
                setLoadingState(false);

                if (task.isSuccessful() && task.getResult().exists()) {
                    DataSnapshot snapshot = task.getResult();
                    String role = snapshot.child("role").getValue(String.class);
                    SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();

                    if ("Owner".equals(role)) {
                        editor.putString("UserRole", "owner").apply();

                        Toast.makeText(requireContext(), "Welcome Owner!", Toast.LENGTH_SHORT).show();
                        NavController navController = Navigation.findNavController(requireView());
                        if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.loginFragment) {
                            navController.navigate(R.id.action_loginFragment_to_ownerDashboardFragment);
                        }
                    } else {
                        editor.putString("UserRole", "renter").apply();

                        Toast.makeText(requireContext(), "Welcome Renter!", Toast.LENGTH_SHORT).show();
                        NavController navController = Navigation.findNavController(requireView());
                        if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.loginFragment) {
                            navController.navigate(R.id.action_loginFragment_to_renterHomeFragment);
                        }
                    }
                } else {
                    Snackbar.make(binding.getRoot(), "User profile not found in Realtime Database.", Snackbar.LENGTH_LONG).show();
                }
            });
        } else {
            setLoadingState(false);
            Snackbar.make(binding.getRoot(), "Authentication error.", Snackbar.LENGTH_LONG).show();
        }
    }
    private void setLoadingState(boolean isLoading) {
        binding.btnLogin.setEnabled(!isLoading);
        binding.btnLogin.setText(isLoading ? "Logging in..." : "Login");
        binding.etLoginEmail.setEnabled(!isLoading);
        binding.etLoginPassword.setEnabled(!isLoading);
        binding.tvRegisterLink.setEnabled(!isLoading);
        binding.tvForgotPassword.setEnabled(!isLoading);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}