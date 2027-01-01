package com.example.p2prentalapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int MSG_TYPE_RECEIVED = 0;
    private static final int MSG_TYPE_SENT = 1;
    private List<ChatMessage> chatList;
    private String currentUserId;
    public ChatAdapter(List<ChatMessage> chatList, String currentUserId) {
        this.chatList = chatList;
        this.currentUserId = currentUserId;
    }
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == MSG_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage chatMessage = chatList.get(position);

        if (holder.getItemViewType() == MSG_TYPE_SENT) {
            ((SentMessageViewHolder) holder).tvSentMessage.setText(chatMessage.getMessage());
        } else {
            ((ReceivedMessageViewHolder) holder).tvReceivedMessage.setText(chatMessage.getMessage());
        }
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    @Override
    public int getItemViewType(int position) {
        // Sent Type,Received Type
        if (chatList.get(position).getSenderId().equals(currentUserId)) {
            return MSG_TYPE_SENT;
        } else {
            return MSG_TYPE_RECEIVED;
        }
    }
    // ViewHolders
    static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvSentMessage;
        SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSentMessage = itemView.findViewById(R.id.tvSentMessage);
        }
    }
    static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvReceivedMessage;
        ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReceivedMessage = itemView.findViewById(R.id.tvReceivedMessage);
        }
    }
}