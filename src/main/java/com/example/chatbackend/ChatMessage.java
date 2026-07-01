package com.example.chatbackend;

import java.util.List;

public class ChatMessage {

    private String type;
    private String id;
    private String text;
    private String name;
    private String senderId;
    private String senderName;
    private String sessionId;
    private Boolean isTyping;
    private String time;
    private List<ChatMessage> messages;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public Boolean getIsTyping() { return isTyping; }
    public void setIsTyping(Boolean isTyping) { this.isTyping = isTyping; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
}