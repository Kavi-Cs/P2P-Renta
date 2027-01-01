package com.example.p2prentalapp.ui;

import android.content.Context;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog; // ➕ AlertDialog සඳහා Import එක
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.p2prentalapp.R;
import com.google.firebase.firestore.FirebaseFirestore; // ➕ Firestore Import එක

import java.util.List;
public class OwnerListingAdapter extends RecyclerView.Adapter<OwnerListingAdapter.ViewHolder> {
    private Context context;
    private List<RentalItem> ownerItemList;
    public OwnerListingAdapter(Context context, List<RentalItem> ownerItemList) {
        this.context = context;
        this.ownerItemList = ownerItemList;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rental, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RentalItem item = ownerItemList.get(position);
        holder.tvItemTitle.setText(item.getName());
        holder.tvItemPrice.setText("$" + item.getDailyRate() + " / day");
        holder.tvRating.setText("⭐ " + (item.getRating() != null ? item.getRating() : "N/A"));
        holder.tvItemLocation.setText("📍 " + (item.getLocation() != null ? item.getLocation() : "Unknown"));

        // Glide image loading
        String imageString = item.getImageUrl();
        if (imageString != null && !imageString.isEmpty()) {
            if (imageString.startsWith("http")) {
                Glide.with(context).load(imageString).placeholder(android.R.drawable.ic_menu_gallery).centerCrop().into(holder.ivItemImage);
            } else {
                try {
                    byte[] imageByteArray = Base64.decode(imageString, Base64.DEFAULT);
                    Glide.with(context).asBitmap().load(imageByteArray).placeholder(android.R.drawable.ic_menu_gallery).centerCrop().into(holder.ivItemImage);
                } catch (IllegalArgumentException e) {
                    holder.ivItemImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
        } else {
            holder.ivItemImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Owner item Edit/Delete Options
        holder.itemView.setOnClickListener(v -> {
            CharSequence[] options = new CharSequence[]{"Edit Item", "Delete Item"};

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Manage Listing");
            builder.setItems(options, (dialog, which) -> {
                if (which == 0) {
                    //  1. EDIT ITEM Add
                    Bundle bundle = new Bundle();
                    bundle.putString("itemId", item.getItemId());
                    bundle.putString("name", item.getName());
                    bundle.putString("category", item.getCategory());
                    bundle.putString("description", item.getDescription());
                    bundle.putDouble("dailyRate", item.getDailyRate());
                    bundle.putString("imageUrl", item.getImageUrl());
                    bundle.putBoolean("isEditMode", true); // 🔥 මේකෙන් තමයි අඳුරගන්නේ Edit කරන්නද ආවේ කියලා

                    Navigation.findNavController(v)
                            .navigate(R.id.action_ownerDashboardFragment_to_addItemFragment, bundle);

                } else if (which == 1) {
                    // 2. DELETE ITEM
                    new AlertDialog.Builder(context)
                            .setTitle("Delete Item")
                            .setMessage("Are you sure you want to delete " + item.getName() + "?")
                            .setPositiveButton("Yes, Delete", (dialogInterface, i) -> deleteItemFromFirestore(item.getItemId(), position))
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });
            builder.show();
        });
    }

    // Firebase:ItemDelete Method
    private void deleteItemFromFirestore(String itemId, int position) {
        FirebaseFirestore.getInstance().collection("Items").document(itemId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // remove firebase and local store
                    ownerItemList.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Item deleted successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to delete item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    @Override
    public int getItemCount() {
        return ownerItemList.size();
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