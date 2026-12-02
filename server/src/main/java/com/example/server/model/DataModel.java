package com.example.server.model;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class DataModel {
    private static ArrayList<MailBox>storedMailBox;
    private final ListProperty<MailBox>selectedInboxMails;
    private final ListProperty<String>currentMailProperty;
    private final ObservableList<Text>terminalList;

    public enum ServerOperation {
        INITIALIZATION("#d97706"),
        ADDING("#34d399"),
        DELETING("#fb7185"),
        LOGIN("#60a5fa"),
        POLLING("#eab308"),
        DISCONNECTING("#a78bfa");

        private final String color;

        ServerOperation(String color) {
            this.color = color;
        }

        public static String getColor(int index) {
            return values()[index].color;
        }
    }

    public DataModel() {
        storedMailBox = new ArrayList<>();
        selectedInboxMails = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentMailProperty = new SimpleListProperty<>(FXCollections.observableArrayList());
        terminalList = FXCollections.observableArrayList();
    }

    public ListProperty<MailBox>getSelectedInboxProperty() {
        return selectedInboxMails;
    }

    public ListProperty<String>getCurrentMailProperty() {
        return currentMailProperty;
    }

    public ObservableList<Text>getTerminalListProperty() {
        return terminalList;
    }

    public int getMailBoxSize() {
        return storedMailBox.size();
    }

    public List<Email>getUserMails(String userMail) {
        for(MailBox lookingBox : storedMailBox) {
            if(lookingBox.getMailBoxEmail().equals(userMail)) {
                return lookingBox.getMails();
            }
        }
        return null;
    }

    public boolean addMailToMailBox(String userMail, String messageId, String from, String to, String subject, String body, boolean isRead) {
        for(MailBox lookingBox : storedMailBox) {
            if(lookingBox.getMailBoxEmail().equals(userMail)) {
                lookingBox.addMail(messageId, from, to, subject, body, isRead);
                return true;
            }
        }
        return false;
    }

    public boolean deleteMailFromMailBox(String userMail, String messageId) {
        for(MailBox lookingBox : storedMailBox) {
            if(lookingBox.getMailBoxEmail().equals(userMail)) {
                List<Email>mails = lookingBox.getMails();
                for(Email mail : mails) {
                    if(mail.getId().equals(messageId)) {
                        mails.remove(mail);
                        return true;
                    }
                }
                return false;
            }
        }
        return false;
    }

    public boolean checkUserMail(String userMail) {
        for(MailBox lookingBox : storedMailBox) {
            if(lookingBox.getMailBoxEmail().equals(userMail))
                return true;
        }
        return false;
    }

    public void initializeData() {
        loadMailBox();
        displayMailBox();
        addLog(0, "Inizializzazione server - Carico le inbox degli account");
        addLog(0, "Mailbox caricate - In attesa di client");
    }

    private void displayMailBox() {
        selectedInboxMails.addAll(storedMailBox);
    }

    private void loadMailBox() {
        JSONParser parser = new JSONParser();
        try(FileReader reader = new FileReader("src/main/resources/accounts.json")) {
            JSONArray accountsArray = (JSONArray) parser.parse(reader);

            for(Object obj : accountsArray) {
                JSONObject account = (JSONObject) obj;
                String mailString = (String) account.get("AccountMail");
                String nameString = (String) account.get("AccountName");

                MailBox mailBox = new MailBox(nameString, mailString);
                JSONArray inbox = (JSONArray) account.get("Inbox");
                for(Object box : inbox) {
                    JSONObject mail = (JSONObject) box;
                    String messageId = (String) mail.get("MessageId");
                    String from = (String) mail.get("From");
                    String to = (String) mail.get("To");
                    String subject = (String) mail.get("Subject");
                    String body = (String) mail.get("Body");
                    boolean isRead = (boolean) mail.get("IsRead");
                    mailBox.addMail(messageId, from, to, subject, body, isRead);
                }
                storedMailBox.add(mailBox);
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void addLog(int operationIndex, String message) {
        Platform.runLater(() -> {
            Text row = new Text(message);
            row.setFill(Color.web(ServerOperation.getColor(operationIndex)));
            terminalList.add(row);
        });
    }
}