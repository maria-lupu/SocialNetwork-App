package org.example.config.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Message {
    private Long id;
    private User from;
    private List<User> to;
    private String message;
    private LocalDateTime data;
    private Message reply;

    public Message(Long id, User from, List<User> to, String message, LocalDateTime data, Message reply) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.message = message;
        this.data = data;
        this.reply = null;
        this.reply = reply;
    }

    public Message(User from, List<User> to, String message, LocalDateTime data, Message reply) {
        this.from = from;
        this.to = to;
        this.message = message;
        this.data = data;
        this.reply = reply;
    }

    // Getters
    public Long getId() { return id; }
    public User getFrom() { return from; }
    public List<User> getTo() { return to; }
    public String getMessage() { return message; }
    public LocalDateTime getData() { return data; }
    public Message getReply() { return reply; }
}