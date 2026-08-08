package com.group14.embassysystem.Security_supervisor;

import java.time.LocalDateTime;

/**
 * Represents one sent or received security-incident message.
 */
public class SecurityMessage {
    private final String senderId;
    private final String recipientId;
    private final String content;
    private final LocalDateTime sentAt;

    public SecurityMessage(String senderId, String recipientId, String content) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
    }

    public String getSenderId() {
        return senderId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public boolean isSentBySupervisor() {
        return senderId.equals(SecurityDataStore.SUPERVISOR_USER_ID);
    }
}
