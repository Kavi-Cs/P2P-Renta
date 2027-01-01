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

public class PayoutDetailsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_payout_details, container, false);
        ImageView btnBackPayout = view.findViewById(R.id.btnBackPayout);
        Button btnAddBank = view.findViewById(R.id.btnAddBank);
        // Back Button
        btnBackPayout.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        // 🏦 Bank Bottom Sheet
        btnAddBank.setOnClickListener(v -> {
            AddBankBottomSheet bankBottomSheet = new AddBankBottomSheet();
            bankBottomSheet.show(getParentFragmentManager(), "AddBankBottomSheet");
        });
        return view;
    }
}