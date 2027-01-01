package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.p2prentalapp.R;

public class PaymentMethodsFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_payment_methods, container, false);
        ImageView btnBackPayment = view.findViewById(R.id.btnBackPayment);
        Button btnAddCard = view.findViewById(R.id.btnAddCard);
        // Back Button
        btnBackPayment.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());
        // Bottom Sheet call
        btnAddCard.setOnClickListener(v -> {
            AddCardBottomSheet bottomSheet = new AddCardBottomSheet();
            bottomSheet.show(getParentFragmentManager(), "AddCardBottomSheet");
        });
        return view;
    }
}