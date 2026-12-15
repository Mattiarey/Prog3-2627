package com.example.server.model;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class Email {
    private final String messageId;
    private final String from;
    private final String to;
    private final String cc;
    private final String subject;
    private final String body;
    private boolean isRead;

    public Email(String messageId, String from, String to, String cc, String subject, String body, boolean isRead) {
        this.messageId = messageId;
        this.from = from;
        this.to = to;
        this.cc = cc;
        this.subject = subject;
        this.body = body;
        this.isRead = isRead;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getCC() {
        return cc;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public boolean getIsRead() {
        return isRead;
    }

    public String getId() {
        return messageId;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    @Override
    public String toString() {
        return "From: " + from + " Subject: " + subject + "\n";
    }
}