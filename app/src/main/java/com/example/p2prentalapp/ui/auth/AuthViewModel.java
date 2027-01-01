package com.example.p2prentalapp.ui.auth;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.p2prentalapp.data.repository.AuthRepository;
public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<AuthRepository.AuthState> authStateLiveData;
    public AuthViewModel() {
        authRepository = new AuthRepository();
        authStateLiveData = new MutableLiveData<>();
    }
    public LiveData<AuthRepository.AuthState> getAuthState() {
        return authStateLiveData;
    }
    public void login(String email, String password) {
        authRepository.loginUser(email, password, authStateLiveData);
    }
    public void register(String fullName, String email, String password, String phoneNumber, String role) {
        authRepository.registerUser(fullName, email, password, phoneNumber, role, authStateLiveData);
    }
}
