package com.example.p2prentalapp;

import android.content.Intent; // අලුතින් එකතු කළා (Map එකට යන්න)
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class ItemDetailActivity extends AppCompatActivity {
    private ImageView detailImageView;
    private TextView detailTitleTxt, detailPriceTxt, detailLocationTxt, detailRatingTxt;
    private Button btnRentNow;
    private DatabaseReference bookingsRef;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);
        detailImageView = findViewById(R.id.detailImageView);
        detailTitleTxt = findViewById(R.id.detailTitleTxt);
        detailPriceTxt = findViewById(R.id.detailPriceTxt);
        detailLocationTxt = findViewById(R.id.detailLocationTxt);
        detailRatingTxt = findViewById(R.id.detailRatingTxt);
        btnRentNow = findViewById(R.id.btnRentNow);
        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");
        String title = getIntent().getStringExtra("title");
        String price = getIntent().getStringExtra("price");
        String location = getIntent().getStringExtra("location");
        String imageUrl = getIntent().getStringExtra("imageUrl");
        String rating = getIntent().getStringExtra("rating");
        detailTitleTxt.setText(title);
        detailPriceTxt.setText(price);
        detailLocationTxt.setText("📍 " + location);
        detailRatingTxt.setText("⭐ " + rating);
        Glide.with(this)
                .load(imageUrl)
                .into(detailImageView);
        detailLocationTxt.setOnClickListener(v -> {
            Intent intent = new Intent(ItemDetailActivity.this, MapActivity.class);
            intent.putExtra("latitude", 6.5224);
            intent.putExtra("longitude", 80.1145);
            intent.putExtra("location_name", location);

            startActivity(intent);
        });
        btnRentNow.setOnClickListener(v -> {
            String bookingId = bookingsRef.push().getKey();
            HashMap<String, Object> bookingData = new HashMap<>();
            bookingData.put("bookingId", bookingId);
            bookingData.put("itemTitle", title);
            bookingData.put("itemPrice", price);
            bookingData.put("status", "Pending");
            bookingData.put("timestamp", System.currentTimeMillis());

            if (bookingId != null) {
                bookingsRef.child(bookingId).setValue(bookingData)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(ItemDetailActivity.this, "Booking request sent!", Toast.LENGTH_SHORT).show();
                            btnRentNow.setText("Requested");
                            btnRentNow.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                            btnRentNow.setEnabled(false);
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(ItemDetailActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}