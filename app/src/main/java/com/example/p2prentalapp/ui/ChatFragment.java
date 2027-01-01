package com.example.p2prentalapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatFragment extends Fragment {
    private TextView tvReceiverName;
    private ImageView btnBack;
    private RecyclerView rvChatMessages;
    private EditText etMessage;
    private FloatingActionButton btnSendMessage;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String currentUserId;
    private String receiverId;
    private String receiverName;
    private String chatRoomId;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessageList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        tvReceiverName = view.findViewById(R.id.tvReceiverName);
        btnBack = view.findViewById(R.id.btnBack);
        rvChatMessages = view.findViewById(R.id.rvChatMessages);
        etMessage = view.findViewById(R.id.etMessage);
        btnSendMessage = view.findViewById(R.id.btnSendMessage);
        currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        if (getArguments() != null) {
            receiverId = getArguments().getString("receiverId");
            receiverName = getArguments().getString("receiverName", "Owner");
            tvReceiverName.setText(receiverName);
        }
        if (currentUserId != null && receiverId != null) {
            if (currentUserId.compareTo(receiverId) < 0) {
                chatRoomId = currentUserId + "_" + receiverId;
            } else {
                chatRoomId = receiverId + "_" + currentUserId;
            }
        }
        rvChatMessages.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        chatMessageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessageList, currentUserId);
        rvChatMessages.setAdapter(chatAdapter);
        readMessages();
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        btnSendMessage.setOnClickListener(v -> sendMessage());
        return view;
    }
    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(messageText) || chatRoomId == null) return;
        long timestamp = System.currentTimeMillis();
        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("senderId", currentUserId);
        messageMap.put("receiverId", receiverId);
        messageMap.put("message", messageText);
        messageMap.put("timestamp", timestamp);
        Map<String, Object> roomMap = new HashMap<>();
        roomMap.put("participants", Arrays.asList(currentUserId, receiverId));
        roomMap.put("lastMessage", messageText);
        roomMap.put("timestamp", timestamp);
        db.collection("Chats").document(chatRoomId)
                .set(roomMap, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    db.collection("Chats").document(chatRoomId)
                            .collection("Messages").document()
                            .set(messageMap)
                            .addOnSuccessListener(aVoid2 -> etMessage.setText(""))
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to send message", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update chat room", Toast.LENGTH_SHORT).show());
    }
    // Real time messages
    private void readMessages() {
        if (chatRoomId == null) return;
        db.collection("Chats").document(chatRoomId).collection("Messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("Chat", "Listen failed.", error);
                        return;
                    }
                    if (value != null) {
                        chatMessageList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            ChatMessage chat = doc.toObject(ChatMessage.class);
                            if (chat != null) {
                                chatMessageList.add(chat);
                            }
                        }
                        chatAdapter.notifyDataSetChanged();
                        if (!chatMessageList.isEmpty()) {
                            rvChatMessages.smoothScrollToPosition(chatMessageList.size() - 1);
                        }
                    }
                });
    }
}