package org.example.config.domain;

import java.time.LocalDateTime;

public class FriendRequest {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String senderUsername;
    private String status;         // "pending", "approved", "rejected"
    private LocalDateTime sentAt;

    // Constructor complet
    public FriendRequest(Long id, Long senderId, Long receiverId, String senderUsername, String status, LocalDateTime sentAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderUsername = senderUsername;
        this.status = status;
        this.sentAt = sentAt;
    }

    // Gettere (Esențiale pentru GUI)
    public Long getId() { return id; }
    public Long getSenderId() { return senderId; }
    public Long getReceiverId() { return receiverId; }
    public String getSenderName() { return senderUsername; }
    public String getStatus() { return status; }
    public LocalDateTime getSentAt() { return sentAt; }

    // Settere
    public void setStatus(String status) { this.status = status; }
}