package com.example.server.model;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.util.ArrayList;
import java.util.List;

public class MailBox {
    private final String mailBoxName;
    private final String mailBoxEmail;
    private final List<Email> emails;

    public MailBox(String mailBoxName, String mailBoxEmail) {
        this.mailBoxName = mailBoxName;
        this.mailBoxEmail = mailBoxEmail;
        this.emails = new ArrayList<>();
    }

    public void addMail(String messageId, String from, String to, String cc, String subject, String body, boolean isRead) {
        emails.add(new Email(messageId, from, to, cc, subject, body, isRead));
    }

    public String getMailBoxName() {
        return mailBoxName;
    }

    public String getMailBoxEmail() {
        return mailBoxEmail;
    }

    public List<Email> getMailsNotDownloaded(String id) {
        ArrayList<Email> mailsCopy = new ArrayList<>();
        for (Email email : emails) {
            if (email.getId().compareTo(id) > 0)
                mailsCopy.add(email);
        }
        return mailsCopy;
    }

    public List<Email> getMails() {
        return emails;
    }

    @Override
    public String toString() {
        return "Nome: " + mailBoxName + " Mail: " + mailBoxEmail;
    }
}