package com.example.p2prentalapp.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.p2prentalapp.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddCardBottomSheet extends BottomSheetDialogFragment {
    private EditText etCardName, etCardNumber, etExpiry, etCvc;
    private Button btnSaveCard;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_add_card, container, false);
        etCardName = view.findViewById(R.id.etCardName);
        etCardNumber = view.findViewById(R.id.etCardNumber);
        etExpiry = view.findViewById(R.id.etExpiry);
        etCvc = view.findViewById(R.id.etCvc);
        btnSaveCard = view.findViewById(R.id.btnSaveCard);
        btnSaveCard.setOnClickListener(v -> saveCardDetails());
        return view;
    }
    private void saveCardDetails() {
        String name = etCardName.getText().toString().trim();
        String number = etCardNumber.getText().toString().trim();
        String expiry = etExpiry.getText().toString().trim();
        String cvc = etCvc.getText().toString().trim();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(number) || TextUtils.isEmpty(expiry) || TextUtils.isEmpty(cvc)) {
            Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }
        if (number.length() < 16) {
            Toast.makeText(getContext(), "Invalid Card Number", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(getContext(), "Card Added Successfully!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}