package com.example.p2prentalapp.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import com.example.p2prentalapp.data.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AuthRepository {
    private final FirebaseAuth firebaseAuth;
    private final DatabaseReference realtimeDatabase;

    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
        realtimeDatabase = FirebaseDatabase.getInstance().getReference();
    }

    /**
     * Registers a new user with email and password, then creates a profile in Realtime Database.
     */
    public void registerUser(String fullName, String email, String password, String phoneNumber, String role, MutableLiveData<AuthState> authStateLiveData) {
        authStateLiveData.setValue(new AuthState.Loading());
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        if (firebaseUser != null) {
                            saveUserToRealtimeDatabase(firebaseUser.getUid(), fullName, email, phoneNumber, role, authStateLiveData);
                        }
                    } else {
                        authStateLiveData.setValue(new AuthState.Error(task.getException() != null ? task.getException().getMessage() : "Registration failed"));
                    }
                });
    }

    /**
     * Authenticates an existing user and verifies their profile exists in Realtime Database.
     */
    public void loginUser(String email, String password, MutableLiveData<AuthState> authStateLiveData) {
        authStateLiveData.setValue(new AuthState.Loading());
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Login වුණාට පස්සේ Realtime Database එකෙන් Profile එක තියෙනවද කියලා බලනවා
                            checkUserProfileInRealtimeDatabase(firebaseUser.getUid(), authStateLiveData);
                        }
                    } else {
                        authStateLiveData.setValue(new AuthState.Error(task.getException() != null ? task.getException().getMessage() : "Login failed"));
                    }
                });
    }

    private void saveUserToRealtimeDatabase(String uid, String fullName, String email, String phoneNumber, String role, MutableLiveData<AuthState> authStateLiveData) {
        User user = new User(uid, fullName, email, phoneNumber, role, false);
        realtimeDatabase.child("users").child(uid).setValue(user)
                .addOnSuccessListener(aVoid -> authStateLiveData.setValue(new AuthState.Success("Registration and profile creation successful")))
                .addOnFailureListener(e -> authStateLiveData.setValue(new AuthState.Error("Failed to save user profile: " + e.getMessage())));
    }

    private void checkUserProfileInRealtimeDatabase(String uid, MutableLiveData<AuthState> authStateLiveData) {
        realtimeDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Profile එක Realtime Database එකේ තියෙනවා නම් විතරක් Login එක Success කරනවා
                    authStateLiveData.setValue(new AuthState.Success("Login successful"));
                } else {
                    // නැත්නම් මේ මැසේජ් එක දෙනවා
                    authStateLiveData.setValue(new AuthState.Error("User profile not found in Realtime Database"));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                authStateLiveData.setValue(new AuthState.Error(error.getMessage()));
            }
        });
    }

    /**
     * Standard state encapsulation class for UI observation.
     */
    public static class AuthState {
        public static class Loading extends AuthState {}
        public static class Success extends AuthState {
            public final String message;
            public Success(String message) { this.message = message; }
        }
        public static class Error extends AuthState {
            public final String errorMessage;
            public Error(String errorMessage) { this.errorMessage = errorMessage; }
        }
    }
}