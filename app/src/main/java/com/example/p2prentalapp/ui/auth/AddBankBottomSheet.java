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
public class AddBankBottomSheet extends BottomSheetDialogFragment {
    private EditText etAccountName, etBankName, etBranchName, etAccountNumber;
    private Button btnSaveBank;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_add_bank, container, false);
        etAccountName = view.findViewById(R.id.etAccountName);
        etBankName = view.findViewById(R.id.etBankName);
        etBranchName = view.findViewById(R.id.etBranchName);
        etAccountNumber = view.findViewById(R.id.etAccountNumber);
        btnSaveBank = view.findViewById(R.id.btnSaveBank);
        btnSaveBank.setOnClickListener(v -> saveBankDetails());
        return view;
    }
    private void saveBankDetails() {
        String accName = etAccountName.getText().toString().trim();
        String bankName = etBankName.getText().toString().trim();
        String branch = etBranchName.getText().toString().trim();
        String accNumber = etAccountNumber.getText().toString().trim();
        if (TextUtils.isEmpty(accName) || TextUtils.isEmpty(bankName) || TextUtils.isEmpty(branch) || TextUtils.isEmpty(accNumber)) {
            Toast.makeText(getContext(), "Please fill all bank details", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(getContext(), "Bank Account Linked Successfully!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}