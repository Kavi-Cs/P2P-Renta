package com.example.p2prentalapp.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.Booking;
import com.example.p2prentalapp.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.firestore.DocumentReference;

import java.util.List;

public class BookingRequestAdapter extends RecyclerView.Adapter<BookingRequestAdapter.ViewHolder> {

    private Context context;
    private List<Booking> bookingList;
    private FirebaseFirestore db;

    public BookingRequestAdapter(Context context, List<Booking> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        holder.tvBookingItemName.setText(booking.getItemName());
        holder.tvBookingPrice.setText("Total Earnings: LKR " + (booking.getTotalPrice() != null ? String.valueOf(booking.getTotalPrice()) : "0.00"));
        holder.tvBookingStatus.setText("Status: " + booking.getStatus());

        if ("Pending".equals(booking.getStatus())) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#FFA000")); // Orange
            holder.btnViewDetails.setVisibility(View.VISIBLE);
            holder.btnViewDetails.setText("Review Request");
        } else if ("Approved".equals(booking.getStatus())) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#4CAF50")); // Green
            holder.btnViewDetails.setVisibility(View.VISIBLE);
            holder.btnViewDetails.setText("Manage & Complete");
        } else if ("Completed".equals(booking.getStatus())) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#2196F3")); // Blue
            holder.btnViewDetails.setVisibility(View.VISIBLE);
            holder.btnViewDetails.setText("View Details");
        } else {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#F44336")); // Red
            holder.btnViewDetails.setVisibility(View.GONE);
        }
        holder.btnViewDetails.setOnClickListener(v -> showBookingDetailsBottomSheet(booking, position));
    }

    private void showBookingDetailsBottomSheet(Booking booking, int position) {
        BottomSheetDialog bsDialog = new BottomSheetDialog(context);
        View bsView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_owner_details, null);
        bsDialog.setContentView(bsView);

        TextView tvName = bsView.findViewById(R.id.tvBsRenterName);
        TextView tvPhone = bsView.findViewById(R.id.tvBsRenterPhone);
        TextView tvNIC = bsView.findViewById(R.id.tvBsRenterNIC);
        TextView tvAddress = bsView.findViewById(R.id.tvBsRenterAddress);
        TextView tvDates = bsView.findViewById(R.id.tvBsDates);
        TextView tvDuration = bsView.findViewById(R.id.tvBsDuration);
        TextView tvTotal = bsView.findViewById(R.id.tvBsTotal);
        TextView tvPaymentMethod = bsView.findViewById(R.id.tvDialogPaymentMethod);
        MaterialButton btnViewSlip = bsView.findViewById(R.id.btnDialogViewSlip);

        MaterialButton btnApprove = bsView.findViewById(R.id.btnBsApprove);
        MaterialButton btnReject = bsView.findViewById(R.id.btnBsReject);
        LinearLayout layoutActions = bsView.findViewById(R.id.layoutBsActions);

        if (booking.getRenterId() != null) {
            FirebaseDatabase.getInstance().getReference("Users").child(booking.getRenterId())
                    .get().addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            String name = snapshot.child("fullName").getValue(String.class);
                            String phone = snapshot.child("phoneNumber").getValue(String.class);
                            String nic = snapshot.child("idNumber").getValue(String.class);
                            String address = snapshot.child("address").getValue(String.class);

                            tvName.setText("Name: " + (name != null ? name : "Not Verified"));
                            tvPhone.setText("Phone: " + (phone != null ? phone : "N/A"));
                            tvNIC.setText("NIC: " + (nic != null ? nic : "N/A"));
                            tvAddress.setText("Address: " + (address != null ? address : "N/A"));
                        } else {
                            tvName.setText("Name: Unknown User");
                        }
                    }).addOnFailureListener(e -> Toast.makeText(context, "Failed to load user details", Toast.LENGTH_SHORT).show());
        }

        String startDate = booking.getStartDate() != null ? booking.getStartDate() : "N/A";
        String endDate = booking.getEndDate() != null ? booking.getEndDate() : "N/A";

        tvDates.setText("Dates: " + startDate + " to " + endDate);
        tvDuration.setText("Duration: " + (booking.getDurationDays() != null ? booking.getDurationDays() : "N/A") + " Days");
        tvTotal.setText(String.format("Total: Rs. %.2f", booking.getTotalPrice() != null ? booking.getTotalPrice() : 0.00));
        String paymentMethod = booking.getPaymentMethod();
        String slipUrl = booking.getPaymentSlipUrl();

        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            tvPaymentMethod.setText("Payment Method: " + paymentMethod);
        } else {
            tvPaymentMethod.setText("Payment Method: Pending");
        }

        if ("Bank Transfer".equals(paymentMethod) && slipUrl != null && !slipUrl.isEmpty()) {
            btnViewSlip.setVisibility(View.VISIBLE);
            btnViewSlip.setOnClickListener(view -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(slipUrl));
                context.startActivity(browserIntent);
            });
        } else {
            btnViewSlip.setVisibility(View.GONE);
        }
        if ("Pending".equals(booking.getStatus())) {
            layoutActions.setVisibility(View.VISIBLE);

            btnApprove.setOnClickListener(view -> {
                if ("Bank Transfer".equals(paymentMethod) && (slipUrl == null || slipUrl.isEmpty())) {
                    Toast.makeText(context, "Cannot approve! Waiting for renter to upload slip.", Toast.LENGTH_LONG).show();
                    return;
                }

                updateBookingAndItemStatus(booking, position, "Approved", "Rented");
                bsDialog.dismiss();
            });
            btnReject.setOnClickListener(view -> {
                updateBookingAndItemStatus(booking, position, "Rejected", "Available");
                bsDialog.dismiss();
            });
        } else if ("Approved".equals(booking.getStatus())) {
            layoutActions.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.GONE);
            btnApprove.setText("Mark as Returned (Complete)");
            btnApprove.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2196F3")));

            btnApprove.setOnClickListener(view -> {
                updateBookingAndItemStatus(booking, position, "Completed", "Available");
                bsDialog.dismiss();
            });
        } else {
            layoutActions.setVisibility(View.GONE);
        }
        bsDialog.show();
    }
    private void updateBookingAndItemStatus(Booking booking, int position, String newBookingStatus, String newItemStatus) {
        WriteBatch batch = db.batch();
        DocumentReference bookingRef = db.collection("Bookings").document(booking.getBookingId());
        batch.update(bookingRef, "status", newBookingStatus);
        if (booking.getItemId() != null && !booking.getItemId().isEmpty()) {
            DocumentReference itemRef = db.collection("Items").document(booking.getItemId());
            batch.update(itemRef, "status", newItemStatus);
        }
        batch.commit().addOnSuccessListener(aVoid -> {
            booking.setStatus(newBookingStatus);
            notifyItemChanged(position);
            Toast.makeText(context, "Marked as " + newBookingStatus, Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(context, "Error updating status", Toast.LENGTH_SHORT).show();
        });
    }
    @Override
    public int getItemCount() {
        return bookingList.size();
    }
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingItemName, tvBookingPrice, tvBookingStatus;
        MaterialButton btnViewDetails;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingItemName = itemView.findViewById(R.id.tvBookingItemName);
            tvBookingPrice = itemView.findViewById(R.id.tvBookingPrice);
            tvBookingStatus = itemView.findViewById(R.id.tvBookingStatus);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}