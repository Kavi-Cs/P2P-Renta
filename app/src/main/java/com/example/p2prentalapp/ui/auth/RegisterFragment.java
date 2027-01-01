package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.p2prentalapp.R;
import com.example.p2prentalapp.data.repository.AuthRepository;
import com.example.p2prentalapp.databinding.FragmentRegisterBinding;
import com.google.android.material.snackbar.Snackbar;

public class RegisterFragment extends Fragment {
    private FragmentRegisterBinding binding;
    private AuthViewModel authViewModel;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        initUi();
        setupListeners();
        observeViewModel();
    }
    private void initUi() {
        binding.toggleRoleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnRoleRenter) {
                    binding.btnRoleRenter.setStrokeColorResource(R.color.purple_500);
                    binding.btnRoleOwner.setStrokeColorResource(R.color.purple_200);
                } else if (checkedId == R.id.btnRoleOwner) {
                    binding.btnRoleOwner.setStrokeColorResource(R.color.purple_500);
                    binding.btnRoleRenter.setStrokeColorResource(R.color.purple_200);
                }
            }
        });
    }
    private void setupListeners() {
        binding.btnRegister.setOnClickListener(v -> {
            if (validateInputs()) {
                performRegistration();
            }
        });
        binding.tvLoginLink.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.registerFragment) {
                navController.navigate(R.id.action_registerFragment_to_loginFragment);
            }
        });
    }
    private boolean validateInputs() {
        String name = binding.etFullName.getText().toString().trim();
        String email = binding.etRegEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etRegPassword.getText().toString().trim();
        String confirmPassword = binding.etRegConfirmPassword.getText().toString().trim();
        boolean isValid = true;
        if (name.isEmpty()) {
            binding.tilFullName.setError("Name is required");
            isValid = false;
        } else {
            binding.tilFullName.setError(null);
        }
        if (email.isEmpty()) {
            binding.tilRegEmail.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilRegEmail.setError("Please enter a valid email address");
            isValid = false;
        } else {
            binding.tilRegEmail.setError(null);
        }

        if (phone.isEmpty()) {
            binding.tilPhone.setError("Phone number is required");
            isValid = false;
        } else if (phone.length() < 9) {
            binding.tilPhone.setError("Enter a valid phone number");
            isValid = false;
        } else {
            binding.tilPhone.setError(null);
        }
        if (password.isEmpty()) {
            binding.tilRegPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            binding.tilRegPassword.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            binding.tilRegPassword.setError(null);
        }
        if (confirmPassword.isEmpty()) {
            binding.tilRegConfirmPassword.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            binding.tilRegConfirmPassword.setError("Passwords do not match!");
            isValid = false;
        } else {
            binding.tilRegConfirmPassword.setError(null);
        }
        return isValid;
    }
    private void performRegistration() {
        String name = binding.etFullName.getText().toString().trim();
        String email = binding.etRegEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etRegPassword.getText().toString().trim();
        String selectedRole = binding.toggleRoleGroup.getCheckedButtonId() == R.id.btnRoleRenter
                ? "Renter"
                : "Owner";
        authViewModel.register(name, email, password, phone, selectedRole);
    }
    private void observeViewModel() {
        authViewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            if (state instanceof AuthRepository.AuthState.Loading) {
                setLoadingState(true);

            } else if (state instanceof AuthRepository.AuthState.Success) {
                setLoadingState(false);

                String successMessage = ((AuthRepository.AuthState.Success) state).message;
                Snackbar.make(binding.getRoot(), successMessage, Snackbar.LENGTH_SHORT).show();

                NavController navController = Navigation.findNavController(requireView());
                if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.registerFragment) {
                    navController.navigate(R.id.action_registerFragment_to_loginFragment);
                }

            } else if (state instanceof AuthRepository.AuthState.Error) {
                setLoadingState(false);

                String errorMessage = ((AuthRepository.AuthState.Error) state).errorMessage;
                Snackbar.make(binding.getRoot(), errorMessage, Snackbar.LENGTH_LONG).show();
            }
        });
    }
    private void setLoadingState(boolean isLoading) {
        binding.btnRegister.setEnabled(!isLoading);
        binding.btnRegister.setText(isLoading ? "Creating Account..." : "Create Account");

        binding.etFullName.setEnabled(!isLoading);
        binding.etRegEmail.setEnabled(!isLoading);
        binding.etPhone.setEnabled(!isLoading);
        binding.etRegPassword.setEnabled(!isLoading);
        binding.etRegConfirmPassword.setEnabled(!isLoading);
        binding.btnRoleRenter.setEnabled(!isLoading);
        binding.btnRoleOwner.setEnabled(!isLoading);
        binding.tvLoginLink.setEnabled(!isLoading);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}