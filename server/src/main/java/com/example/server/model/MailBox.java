package com.example.server.model;

import java.util.ArrayList;
import java.util.List;

public class MailBox {
    private final String mailBoxName;
    private final String mailBoxEmail;
    private final List<Email>emails;

    public MailBox(String mailBoxName, String mailBoxEmail) {
        this.mailBoxName = mailBoxName;
        this.mailBoxEmail = mailBoxEmail;
        this.emails = new ArrayList<>();
    }

    public void addMail(String messageId, String from, String to, String cc, String ccn, String subject, String body, boolean isRead) {
        emails.add(new Email(messageId, from, to, cc, ccn, subject, body, isRead));
    }

    public String getMailBoxName() {
        return mailBoxName;
    }

    public String getMailBoxEmail() {
        return mailBoxEmail;
    }

    public List<Email>mailPolling(List<String>listId) {
        List<Email>mailsData = new ArrayList<>();
        List<String>remainingIds = new ArrayList<>(listId);

        for(Email mail : emails) {
            if(!remainingIds.remove(mail.getId()))
                mailsData.add(mail);
        }

        for(String deletedId : remainingIds) {
            mailsData.add(new Email(deletedId, null, null, null, null, null, null, false));
        }

        return mailsData;
    }

    public List<Email>getMails() {
        return emails;
    }

    @Override
    public String toString() {
        return "Name: " + mailBoxName + " Mail: " + mailBoxEmail;
    }
}