package com.example.server.model;

public class Email {
    private final String messageId;
    private final String from;
    private final String to;
    private final String subject;
    private final String body;
    private final boolean isRead;
    private boolean isDownloaded;

    public Email(String messageId, String from, String to, String subject, String body, boolean isRead) {
        this.messageId = messageId;
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.isRead = isRead;
        this.isDownloaded = false;
    }

    public void setIsDownloaded(boolean isDownloaded) {
        this.isDownloaded = isDownloaded;
    }

    public boolean getIsDownloaded() {
        return isDownloaded;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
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

    @Override
    public String toString() {
        return "From: " + from + " Subject: " + subject + "\n";
    }

}