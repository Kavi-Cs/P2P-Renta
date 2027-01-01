package com.example.p2prentalapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.p2prentalapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatInboxFragment extends Fragment {

    private ImageView btnBack;
    private RecyclerView rvChatInbox;
    private TextView tvEmptyInboxMessage;
    private EditText etSearch; // Search Bar
    private InboxAdapter adapter;
    private List<InboxItem> inboxList;
    private List<InboxItem> originalInboxList;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat_inbox, container, false);
        btnBack = view.findViewById(R.id.btnBack);
        rvChatInbox = view.findViewById(R.id.rvChatInbox);
        tvEmptyInboxMessage = view.findViewById(R.id.tvEmptyInboxMessage);
        etSearch = view.findViewById(R.id.etSearch);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        inboxList = new ArrayList<>();
        originalInboxList = new ArrayList<>(); // Initialize කලා
        adapter = new InboxAdapter(getContext(), inboxList);
        rvChatInbox.setLayoutManager(new LinearLayoutManager(getContext()));
        rvChatInbox.setAdapter(adapter);
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
        loadInboxMessages();
        return view;
    }
    private void loadInboxMessages() {
        if (mAuth.getCurrentUser() == null) return;
        String currentUserId = mAuth.getCurrentUser().getUid();

        db.collection("Chats")
                .whereArrayContains("participants", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("ChatInbox", "Error loading inbox", error);
                        return;
                    }
                    if (value != null) {
                        inboxList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            List<String> participants = (List<String>) doc.get("participants");

                            if (participants != null && participants.size() == 2) {
                                String otherUserId = participants.get(0).equals(currentUserId) ? participants.get(1) : participants.get(0);
                                String lastMessage = doc.getString("lastMessage");
                                Long timestamp = doc.getLong("timestamp");

                                if (timestamp == null) timestamp = 0L;

                                inboxList.add(new InboxItem(doc.getId(), otherUserId, lastMessage, timestamp));
                            }
                        }
                        Collections.sort(inboxList, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                        originalInboxList.clear();
                        originalInboxList.addAll(inboxList);
                        adapter.notifyDataSetChanged();
                        // inbox and no message
                        if (tvEmptyInboxMessage != null) {
                            if (inboxList.isEmpty()) {
                                rvChatInbox.setVisibility(View.GONE);
                                tvEmptyInboxMessage.setVisibility(View.VISIBLE);
                            } else {
                                rvChatInbox.setVisibility(View.VISIBLE);
                                tvEmptyInboxMessage.setVisibility(View.GONE);
                            }
                        }
                    }
                });
    }
    // Search
    private void filter(String text) {
        List<InboxItem> filteredList = new ArrayList<>();

        for (InboxItem item : originalInboxList) {
            if (item.getLastMessage() != null && item.getLastMessage().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        if (adapter != null) {
            adapter.filterList(filteredList);
        }
    }
}