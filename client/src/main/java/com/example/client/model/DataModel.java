package com.example.client.model;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

public class DataModel {
    private final ObservableList<Email>emailList;
    private final SimpleStringProperty currentMailProperty;
    private final SimpleStringProperty serverStatusProperty;
    private String currentUser;
    private String lastIdReceived;
    private List<String>readEmails;

    public DataModel() {
        this.emailList = FXCollections.observableArrayList();
        this.currentMailProperty = new SimpleStringProperty();
        this.serverStatusProperty = new SimpleStringProperty();
        this.lastIdReceived = "0";
        this.currentUser = null;
        this.readEmails = new ArrayList<>();
    }

    public ObservableList<Email>getInboxListProperty() {
        return emailList;
    }

    public SimpleStringProperty getCurrentMailProperty() {
        return currentMailProperty;
    }

    public SimpleStringProperty getServerStatusProperty() {
        return serverStatusProperty;
    }

    public void updateMails(List<Email>newMails) {
        if(!newMails.isEmpty()) {
            Platform.runLater(() -> emailList.addAll(newMails));
            lastIdReceived = newMails.getLast().getId();
        }
    }

    public void deleteMailById(String id) {
        for(Email mail : emailList) {
            if(mail.getId().compareTo(id) == 0) {
                Platform.runLater(() -> deleteMail(mail));
                return;
            }
        }
    }

    public void addEmailRead(String newId) {
        readEmails.add(newId);
    }

    public List<String>getReadEmails() {
        return new ArrayList<>(readEmails);
    }

    public void deleteMail(Email mailToDelete) {
        emailList.remove(mailToDelete);
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;
    }

    public void setServerStatusProperty(String serverStatus) {
        serverStatusProperty.setValue(serverStatus);
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public String getLastIdReceived() {
        return lastIdReceived;
    }

    public void setLastIdReceived(String lastIdReceived) {
        this.lastIdReceived = lastIdReceived;
    }

    public void resetUserInterface() {
        this.currentUser = null;
        this.emailList.clear();
    }

    public void resetInterface() {
        Platform.runLater(this::resetUserInterface);
    }

    public void setServerStatus(String newStatus) {
        Platform.runLater(() -> setServerStatusProperty(newStatus));
    }
}