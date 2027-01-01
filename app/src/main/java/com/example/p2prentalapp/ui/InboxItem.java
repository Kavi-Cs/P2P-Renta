package com.example.p2prentalapp.ui;

public class InboxItem {
    private String roomId;
    private String otherUserId;
    private String lastMessage;
    private long timestamp;
    private int unreadCount;
    public InboxItem() {}
    public InboxItem(String roomId, String otherUserId, String lastMessage, long timestamp) {
        this.roomId = roomId;
        this.otherUserId = otherUserId;
        this.lastMessage = lastMessage;
        this.timestamp = timestamp;
        this.unreadCount = 0;
    }
    public String getRoomId() { return roomId; }
    public String getOtherUserId() { return otherUserId; }
    public String getLastMessage() { return lastMessage; }
    public long getTimestamp() { return timestamp; }
    // Unread Count
    public int getUnreadCount() {
        return unreadCount;
    }
    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
}