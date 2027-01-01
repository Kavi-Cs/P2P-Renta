package com.example.p2prentalapp;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    public interface OnBookingActionListener {
        void onUploadSlipClick(Booking booking, int position);
        void onViewSlipClick(String slipUrl);
    }
    private Context context;
    private List<Booking> bookingList;
    private FirebaseFirestore db;
    private String currentUserId;
    private OnBookingActionListener actionListener;
    public BookingAdapter(Context context, List<Booking> bookingList, OnBookingActionListener actionListener) {
        this.context = context;
        this.bookingList = bookingList;
        this.actionListener = actionListener;
        this.db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            this.currentUserId = "";
        }
    }
    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.btnUploadSlip.setVisibility(View.GONE);
        holder.btnMarkAsPaid.setVisibility(View.GONE);
        holder.btnViewSlip.setVisibility(View.GONE);
        holder.btnChangeStatus.setVisibility(View.GONE);
        holder.btnLeaveReview.setVisibility(View.GONE);
        String displayTitle = booking.getItemName() != null ? booking.getItemName() : booking.getItemTitle();
        holder.tvTitle.setText(displayTitle != null ? displayTitle : "Item");
        Double totalPrice = booking.getTotalPriceAsDouble();
        holder.tvPrice.setText(totalPrice != null ? String.format(Locale.getDefault(), "LKR %.2f", totalPrice) : "LKR 0.00");
        String status = booking.getStatus() != null ? booking.getStatus() : "Pending";
        holder.tvStatus.setText(status);
        if ("Approved".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#16A34A"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#DCFCE7"));
        } else if ("Completed".equalsIgnoreCase(status) || "Reviewed".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#9333EA"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F3E8FF"));
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#D97706"));
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"));
        }
        String paymentStatus = booking.getPaymentStatus() != null ? booking.getPaymentStatus() : "Pending";
        String paymentMethod = booking.getPaymentMethod();
        String slipUrl = booking.getPaymentSlipUrl();
        boolean isRenter = currentUserId.equals(booking.getRenterId());
        boolean isOwner = currentUserId.equals(booking.getOwnerId());
        if ("Paid".equalsIgnoreCase(paymentStatus)) {
            holder.tvPaymentStatus.setText("Payment: PAID ✅");
            holder.tvPaymentStatus.setTextColor(Color.parseColor("#16A34A"));
            holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#DCFCE7"));
            holder.tvSelectedMethod.setVisibility(View.VISIBLE);
            holder.tvSelectedMethod.setText("Method: " + paymentMethod);
            holder.layoutPaymentMethodSelect.setVisibility(View.GONE);
            holder.layoutBankDetails.setVisibility(View.GONE);
            if ("Bank Transfer".equals(paymentMethod) && slipUrl != null && !slipUrl.isEmpty()) {
                holder.btnViewSlip.setVisibility(View.VISIBLE);
                holder.btnViewSlip.setOnClickListener(v -> actionListener.onViewSlipClick(slipUrl));
            }
            if (isOwner) {
                if ("Approved".equalsIgnoreCase(status)) {
                    holder.btnChangeStatus.setVisibility(View.VISIBLE);
                    holder.btnChangeStatus.setText("Mark as Handed Over");
                    holder.btnChangeStatus.setOnClickListener(v -> updateBookingStatus(booking, "Handed Over", position));
                } else if ("Handed Over".equalsIgnoreCase(status)) {
                    holder.btnChangeStatus.setVisibility(View.VISIBLE);
                    holder.btnChangeStatus.setText("Mark as Returned (Complete)");
                    holder.btnChangeStatus.setOnClickListener(v -> updateBookingStatus(booking, "Completed", position));
                }
            }
            if ("Completed".equalsIgnoreCase(status) && isRenter) {
                holder.btnLeaveReview.setVisibility(View.VISIBLE);
                holder.btnLeaveReview.setOnClickListener(v -> showReviewDialog(booking, position));
            }
        } else {
            holder.tvPaymentStatus.setText("Payment: Pending ⏳");
            holder.tvPaymentStatus.setTextColor(Color.parseColor("#D97706"));
            holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#FEF3C7"));
            if (isRenter) {
                if (paymentMethod == null || paymentMethod.isEmpty()) {
                    holder.layoutPaymentMethodSelect.setVisibility(View.VISIBLE);
                    holder.btnConfirmMethod.setOnClickListener(v -> {
                        int selectedId = holder.rgPaymentMethod.getCheckedRadioButtonId();
                        if (selectedId == -1) {
                            Toast.makeText(context, "Please select a method", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String method = selectedId == R.id.rbBankTransfer ? "Bank Transfer" : "Cash";
                        db.collection("Bookings").document(booking.getBookingId()).update("paymentMethod", method)
                                .addOnSuccessListener(a -> { booking.setPaymentMethod(method); notifyItemChanged(position); });
                    });
                } else {
                    holder.layoutPaymentMethodSelect.setVisibility(View.GONE);
                    holder.tvSelectedMethod.setVisibility(View.VISIBLE);
                    holder.tvSelectedMethod.setText("Method: " + paymentMethod);

                    if ("Bank Transfer".equals(paymentMethod)) {
                        holder.layoutBankDetails.setVisibility(View.VISIBLE);
                        loadOwnerBankDetails(booking.getOwnerId(), holder.tvBankInfo);

                        if (slipUrl == null || slipUrl.isEmpty()) {
                            holder.btnUploadSlip.setVisibility(View.VISIBLE);
                            holder.btnUploadSlip.setOnClickListener(v -> actionListener.onUploadSlipClick(booking, position));
                        } else {
                            holder.tvPaymentStatus.setText("Slip Uploaded. Waiting for Owner.");
                            holder.btnViewSlip.setVisibility(View.VISIBLE);
                            holder.btnViewSlip.setOnClickListener(v -> actionListener.onViewSlipClick(slipUrl));
                        }
                    }
                }
            } else if (isOwner) {
                holder.layoutPaymentMethodSelect.setVisibility(View.GONE);
                holder.tvSelectedMethod.setVisibility(View.VISIBLE);
                holder.tvSelectedMethod.setText("Method: " + (paymentMethod != null ? paymentMethod : "Pending Selection from Renter"));
                if ("Bank Transfer".equals(paymentMethod)) {
                    if (slipUrl != null && !slipUrl.isEmpty()) {
                        holder.btnViewSlip.setVisibility(View.VISIBLE);
                        holder.btnViewSlip.setOnClickListener(v -> actionListener.onViewSlipClick(slipUrl));

                        holder.btnMarkAsPaid.setVisibility(View.VISIBLE);
                        holder.btnMarkAsPaid.setText("Approve Payment");
                        holder.btnMarkAsPaid.setOnClickListener(v -> markPaymentAsPaid(booking, position));
                    } else {
                        holder.tvPaymentStatus.setText("Waiting for Slip Upload");
                    }
                } else if ("Cash".equals(paymentMethod)) {
                    holder.btnMarkAsPaid.setVisibility(View.VISIBLE);
                    holder.btnMarkAsPaid.setText("Confirm Cash Received");
                    holder.btnMarkAsPaid.setOnClickListener(v -> markPaymentAsPaid(booking, position));
                }
            }
        }
    }
    private void updateBookingStatus(Booking booking, String newStatus, int position) {
        db.collection("Bookings").document(booking.getBookingId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Status Updated: " + newStatus, Toast.LENGTH_SHORT).show();
                    booking.setStatus(newStatus);
                    notifyItemChanged(position);
                });
    }
    private void markPaymentAsPaid(Booking booking, int position) {
        db.collection("Bookings").document(booking.getBookingId())
                .update("paymentStatus", "Paid")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Payment Approved!", Toast.LENGTH_SHORT).show();
                    booking.setPaymentStatus("Paid");
                    notifyItemChanged(position);
                });
    }
    private void loadOwnerBankDetails(String ownerId, TextView tvBankInfo) {
        if (ownerId == null) return;
        db.collection("Users").document(ownerId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                tvBankInfo.setText("Bank: " + doc.getString("bankName") +
                        "\nAcc No: " + doc.getString("bankAccount") +
                        "\nName: " + doc.getString("fullName"));
            }
        });
    }
    private void showReviewDialog(Booking booking, int position) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_review);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        RatingBar ratingBar = dialog.findViewById(R.id.ratingBar);
        EditText etReviewText = dialog.findViewById(R.id.etReviewText);
        Button btnSubmitReview = dialog.findViewById(R.id.btnSubmitReview);
        btnSubmitReview.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String reviewText = etReviewText.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(context, "Please give at least 1 star!", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> reviewData = new HashMap<>();
            reviewData.put("bookingId", booking.getBookingId());
            reviewData.put("itemId", booking.getItemId());
            reviewData.put("renterId", booking.getRenterId());
            reviewData.put("rating", rating);
            reviewData.put("reviewText", reviewText);
            reviewData.put("timestamp", System.currentTimeMillis());
            db.collection("Reviews").add(reviewData).addOnSuccessListener(documentReference -> {
                db.collection("Bookings").document(booking.getBookingId())
                        .update("status", "Reviewed")
                        .addOnSuccessListener(aVoid -> {
                            booking.setStatus("Reviewed");
                            notifyItemChanged(position);
                            Toast.makeText(context, "Review submitted! Thank you.", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        });
            });
        });
        dialog.show();
    }
    @Override
    public int getItemCount() { return bookingList.size(); }
    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvStatus, tvDate, tvBookingId;
        Button btnLeaveReview, btnViewSlip, btnChangeStatus;
        TextView tvPaymentStatus, tvBankInfo, tvSelectedMethod;
        LinearLayout layoutBankDetails, layoutPaymentMethodSelect;
        Button btnUploadSlip, btnMarkAsPaid, btnConfirmMethod;
        RadioGroup rgPaymentMethod;
        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvBookingTitle);
            tvPrice = itemView.findViewById(R.id.tvBookingPrice);
            tvStatus = itemView.findViewById(R.id.tvBookingStatus);
            tvDate = itemView.findViewById(R.id.tvBookingDate);
            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            btnLeaveReview = itemView.findViewById(R.id.btnLeaveReview);
            btnViewSlip = itemView.findViewById(R.id.btnViewSlip);
            btnChangeStatus = itemView.findViewById(R.id.btnChangeStatus);
            tvPaymentStatus = itemView.findViewById(R.id.tvPaymentStatus);
            tvSelectedMethod = itemView.findViewById(R.id.tvSelectedMethod);
            tvBankInfo = itemView.findViewById(R.id.tvBankInfo);
            layoutBankDetails = itemView.findViewById(R.id.layoutBankDetails);
            layoutPaymentMethodSelect = itemView.findViewById(R.id.layoutPaymentMethodSelect);
            btnUploadSlip = itemView.findViewById(R.id.btnUploadSlip);
            btnMarkAsPaid = itemView.findViewById(R.id.btnMarkAsPaid);
            btnConfirmMethod = itemView.findViewById(R.id.btnConfirmMethod);
            rgPaymentMethod = itemView.findViewById(R.id.rgPaymentMethod);
        }
    }
}