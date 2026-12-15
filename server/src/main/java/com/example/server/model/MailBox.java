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

    // ============== tutti i cacchi del json ======================

    @SuppressWarnings("unchecked")
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("mailBoxName", this.mailBoxName);
        json.put("mailBoxEmail", this.mailBoxEmail);

        JSONArray emailsArray = new JSONArray();
        for (Email email : this.emails) {
            emailsArray.add(email.toJson());
        }
        json.put("emails", emailsArray);

        return json;
    }


    public static MailBox fromJson(JSONObject json) {
        String name = (String) json.get("mailBoxName");
        String address = (String) json.get("mailBoxEmail");

        MailBox mailBox = new MailBox(name, address);

        JSONArray emailsArray = (JSONArray) json.get("emails");
        if (emailsArray != null) {
            for (Object item : emailsArray) {
                JSONObject emailJson = (JSONObject) item;
                mailBox.emails.add(Email.fromJson(emailJson));
            }
        }

        return mailBox;
    }

}