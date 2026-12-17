package com.example.client.model;

public class Email {
    private final String messageId;
    private final String from;
    private final String to;
    private final String cc;
    private final String ccn;
    private final String subject;
    private final String body;
    private boolean isRead;

    public Email(String messageId, String from, String to, String cc, String ccn, String subject, String body, boolean isRead) {
        this.messageId = messageId;
        this.from = from;
        this.to = to;
        this.cc = cc;
        this.ccn = ccn;
        this.subject = subject;
        this.body = body;
        this.isRead = isRead;
    }

    public String getFrom() { return from; }

    public String getTo() {
        return to;
    }

    public String getCC() {
        return cc;
    }

    public String getCCn() {
        return ccn;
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

    public String getSender() {
        return from;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    @Override
    public String toString() {
        return "From: " + from + " Subject: " + subject + "\n";
    }

}