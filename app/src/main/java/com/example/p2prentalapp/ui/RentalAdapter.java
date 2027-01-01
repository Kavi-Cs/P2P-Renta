package com.example.p2prentalapp.ui;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.p2prentalapp.R;

import java.util.List;
public class RentalAdapter extends RecyclerView.Adapter<RentalAdapter.ViewHolder> {
    private Context context;
    private List<RentalItem> rentalItemList;

    public RentalAdapter(Context context, List<RentalItem> rentalItemList) {
        this.context = context;
        this.rentalItemList = rentalItemList;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rental, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RentalItem item = rentalItemList.get(position);
        holder.tvItemTitle.setText(item.getName());
        holder.tvRating.setText("⭐ " + (item.getRating() != null ? item.getRating() : "N/A"));
        holder.tvItemLocation.setText("📍 " + (item.getLocation() != null ? item.getLocation() : "Unknown Location"));
        String imageString = item.getImageUrl();
        if (imageString != null && !imageString.isEmpty()) {
            if (imageString.startsWith("http")) {
                Glide.with(context).load(imageString)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .centerCrop().into(holder.ivItemImage);
            } else {
                try {
                    byte[] imageByteArray = Base64.decode(imageString, Base64.DEFAULT);
                    Glide.with(context).asBitmap().load(imageByteArray)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .centerCrop().into(holder.ivItemImage);
                } catch (IllegalArgumentException e) {
                    holder.ivItemImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
        } else {
            holder.ivItemImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        if ("Rented".equalsIgnoreCase(item.getStatus())) {
            holder.tvItemPrice.setText("🚫 Currently Not Available");
            holder.tvItemPrice.setTextColor(Color.parseColor("#F44336"));
            holder.itemView.setAlpha(0.6f);

            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(context, "This item is currently rented out.", Toast.LENGTH_SHORT).show();
            });
        } else {
            // car available
            holder.tvItemPrice.setText("LKR " + item.getDailyRate() + " / day");
            holder.tvItemPrice.setTextColor(Color.parseColor("#1E293B")); // Default Dark Color
            holder.itemView.setAlpha(1.0f);
            holder.itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putString("itemId", item.getItemId());
                bundle.putString("ownerId", item.getOwnerId());
                bundle.putString("name", item.getName());
                bundle.putString("category", item.getCategory());
                bundle.putString("description", item.getDescription());
                bundle.putDouble("dailyRate", item.getDailyRate());
                bundle.putString("location", item.getLocation());
                bundle.putString("imageUrl", item.getImageUrl());
                bundle.putString("rating", item.getRating());
                Navigation.findNavController(v)
                        .navigate(R.id.action_renterHomeFragment_to_itemDetailFragment, bundle);
            });
        }
    }

    @Override
    public int getItemCount() {
        return rentalItemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivItemImage;
        TextView tvItemTitle, tvItemPrice, tvRating, tvItemLocation;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvItemLocation = itemView.findViewById(R.id.tvItemLocation);
        }
    }
}