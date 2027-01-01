package com.example.p2prentalapp.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class InboxAdapter extends RecyclerView.Adapter<InboxAdapter.ViewHolder> {
    private Context context;
    private List<InboxItem> inboxList;
    private DatabaseReference dbRef;
    public InboxAdapter(Context context, List<InboxItem> inboxList) {
        this.context = context;
        this.inboxList = inboxList;
        this.dbRef = FirebaseDatabase.getInstance().getReference();
    }
    public void filterList(List<InboxItem> filteredList) {
        this.inboxList = filteredList;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inbox, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InboxItem item = inboxList.get(position);
        holder.tvLastMessage.setText(item.getLastMessage());
        // time set
        holder.tvTimestamp.setText(getFormattedTime(item.getTimestamp()));
        // Unread Badge
        if (item.getUnreadCount() > 0) {
            holder.tvUnreadCount.setVisibility(View.VISIBLE);
            holder.tvUnreadCount.setText(String.valueOf(item.getUnreadCount()));
        } else {
            holder.tvUnreadCount.setVisibility(View.GONE);
        }
        dbRef.child("Users").child(item.getOtherUserId())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            setName(snapshot, holder);
                        } else {
                            checkAlternativeNode(item.getOtherUserId(), holder);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        holder.tvInboxUserName.setText("User");
                    }
                });
        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("receiverId", item.getOtherUserId());
            bundle.putString("receiverName", holder.tvInboxUserName.getText().toString());
            Navigation.findNavController(v).navigate(R.id.action_chatInboxFragment_to_chatFragment, bundle);
        });
    }
    private void checkAlternativeNode(String userId, ViewHolder holder) {
        dbRef.child("users").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            setName(snapshot, holder);
                        } else {
                            holder.tvInboxUserName.setText("User");
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        holder.tvInboxUserName.setText("User");
                    }
                });
    }
    private void setName(DataSnapshot snapshot, ViewHolder holder) {
        String name = snapshot.child("name").getValue(String.class);
        if (name == null || name.trim().isEmpty()) {
            name = snapshot.child("fullName").getValue(String.class);
        }
        holder.tvInboxUserName.setText(name != null && !name.trim().isEmpty() ? name : "Unknown User");
    }
    private String getFormattedTime(long timeInMillis) {
        if (timeInMillis == 0) return "";
        Calendar messageTime = Calendar.getInstance();
        messageTime.setTimeInMillis(timeInMillis);
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (DateUtils.isToday(timeInMillis)) {
            return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(timeInMillis));
        } else if (messageTime.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                messageTime.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
            return "Yesterday";
        } else {
            return new SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(new Date(timeInMillis));
        }
    }
    @Override
    public int getItemCount() {
        return inboxList.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInboxUserName, tvLastMessage, tvTimestamp, tvUnreadCount;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInboxUserName = itemView.findViewById(R.id.tvInboxUserName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
        }
    }
}