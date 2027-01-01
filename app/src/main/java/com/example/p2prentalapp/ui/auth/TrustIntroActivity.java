package com.example.p2prentalapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.p2prentalapp.R;
import com.example.p2prentalapp.ui.VerificationActivity;
import com.google.android.material.button.MaterialButton;

public class TrustIntroActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trust_intro);
        MaterialButton btnGoToScan = findViewById(R.id.btnGoToScan);
        // Button Click Event
        btnGoToScan.setOnClickListener(v -> {
            // VerificationActivity Scan page
            Intent intent = new Intent(TrustIntroActivity.this, VerificationActivity.class);
            startActivity(intent);
            if (!isFinishing()) {
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }
}
