package com.example.server.model;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class DataModel {
    public enum ServerOperation {
        INITIALIZATION("op-init"),
        LOGIN("op-login"),
        POLLING("op-poll"),
        ADDING("op-add"),
        DELETING("op-del"),
        DISCONNECTING("op-disc");

        private final String styleClass;

        ServerOperation(String styleClass) {
            this.styleClass = styleClass;
        }

        public String getStyleClass() {
            return styleClass;
        }
    }

    private static ArrayList<MailBox>storedMailBox;
    private final ListProperty<MailBox>selectedInboxMails;
    private final ListProperty<String>currentMailProperty;
    private final ObservableList<Label>terminalList;

    public DataModel() {
        storedMailBox = new ArrayList<>();
        selectedInboxMails = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentMailProperty = new SimpleListProperty<>(FXCollections.observableArrayList());
        terminalList = FXCollections.observableArrayList();
    }

    public void resetMailBox(String user) {
        for(MailBox mb : storedMailBox) {
            if(mb.getMailBoxEmail().equals(user)) {
                mb.resetDownloadedMails();
                break;
            }
        }
    }

    public ListProperty<MailBox>getSelectedInboxProperty() {
        return selectedInboxMails;
    }

    public ListProperty<String>getCurrentMailProperty() {
        return currentMailProperty;
    }

    public ObservableList<Label>getTerminalListProperty() {
        return terminalList;
    }

    public int getMailBoxSize() {
        return storedMailBox.size();
    }

    public List<Email>getUserMails(String userMail) {
        for(MailBox lookingBox : storedMailBox) {
            if(lookingBox.getMailBoxEmail().equals(userMail))
                return lookingBox.getMailsNotDownloaded();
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
        addLog(ServerOperation.INITIALIZATION, "Inizializzazione server - Carico le inbox degli account");
        addLog(ServerOperation.INITIALIZATION, "Mailbox caricate - In attesa di client");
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

    public void addLog(ServerOperation operation, String message) {
        Platform.runLater(() -> {
            Label row = new Label(message);
            row.getStyleClass().add(operation.getStyleClass());
            terminalList.add(row);
        });
    }
}