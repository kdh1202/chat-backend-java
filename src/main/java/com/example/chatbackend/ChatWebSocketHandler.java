package com.example.chatbackend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final int MAX_HISTORY = 100;

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> names = new ConcurrentHashMap<>();
    private final List<ChatMessage> history = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        sendWelcome(session);
       
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatMessage incoming = mapper.readValue(message.getPayload(), ChatMessage.class);
        if (incoming.getType() == null) return;

        switch (incoming.getType()) {
            case "join" -> handleJoin(session, incoming);
            case "message" -> handleMessage(session, incoming);
            case "typing" -> handleTyping(session, incoming);
            default -> { }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        String name = names.remove(session.getId());

        if (name != null) {
            ChatMessage system = systemMessage(name + "님이 퇴장했습니다.");
            addToHistory(system);
            broadcast(system);
        }
    }

    private void handleJoin(WebSocketSession session, ChatMessage incoming) throws Exception {
        String name = (incoming.getName() == null || incoming.getName().isBlank())
                ? "익명"
                : incoming.getName().trim();
        if (name.length() > 20) {
            name = name.substring(0, 20);
        }
        names.put(session.getId(), name);

        ChatMessage system = systemMessage(name + "님이 입장했습니다.");
        addToHistory(system);
        broadcast(system);
    }

    private void handleMessage(WebSocketSession session, ChatMessage incoming) throws Exception {
        if (incoming.getText() == null || incoming.getText().isBlank()) return;

        String text = incoming.getText().trim();
        if (text.length() > 1000) {
            text = text.substring(0, 1000);
        }

        ChatMessage chat = new ChatMessage();
        chat.setType("message");
        chat.setId(session.getId() + "-" + System.currentTimeMillis());
        chat.setText(text);
        chat.setSenderId(session.getId());
        chat.setSenderName(names.getOrDefault(session.getId(), "익명"));
        chat.setTime(Instant.now().toString());

        addToHistory(chat);
        broadcast(chat);
    }

    private void handleTyping(WebSocketSession session, ChatMessage incoming) throws Exception {
        ChatMessage typing = new ChatMessage();
        typing.setType("typing");
        typing.setSenderId(session.getId());
        typing.setSenderName(names.getOrDefault(session.getId(), "익명"));
        typing.setIsTyping(Boolean.TRUE.equals(incoming.getIsTyping()));

        broadcastExcept(session.getId(), typing);
    }

    private ChatMessage systemMessage(String text) {
        ChatMessage system = new ChatMessage();
        system.setType("system");
        system.setId("sys-" + System.currentTimeMillis());
        system.setText(text);
        system.setTime(Instant.now().toString());
        return system;
    }

    private void addToHistory(ChatMessage msg) {
        history.add(msg);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
    }

    private void sendWelcome(WebSocketSession session) throws Exception {
        ChatMessage welcome = new ChatMessage();
        welcome.setType("welcome");
        welcome.setSessionId(session.getId());
        session.sendMessage(new TextMessage(mapper.writeValueAsString(welcome)));
    }

    private void sendHistory(WebSocketSession session) throws Exception {
        ChatMessage historyMsg = new ChatMessage();
        historyMsg.setType("history");
        historyMsg.setMessages(new ArrayList<>(history));
        session.sendMessage(new TextMessage(mapper.writeValueAsString(historyMsg)));
    }

    private void broadcast(ChatMessage msg) throws Exception {
        String payload = mapper.writeValueAsString(msg);
        for (WebSocketSession s : sessions.values()) {
            if (s.isOpen()) {
                s.sendMessage(new TextMessage(payload));
            }
        }
    }

    private void broadcastExcept(String excludeSessionId, ChatMessage msg) throws Exception {
        String payload = mapper.writeValueAsString(msg);
        for (WebSocketSession s : sessions.values()) {
            if (s.isOpen() && !s.getId().equals(excludeSessionId)) {
                s.sendMessage(new TextMessage(payload));
            }
        }
    }
}