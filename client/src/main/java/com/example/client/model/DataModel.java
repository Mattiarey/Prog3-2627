package com.example.client.model;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataModel {
    private final ObservableList<Email>emailList;
    private final SimpleStringProperty currentMailProperty;
    private final SimpleStringProperty serverStatusProperty;
    private String currentUser;
    private List<String>mailBoxIdList;

    public DataModel() {
        this.emailList = FXCollections.observableArrayList();
        this.currentMailProperty = new SimpleStringProperty();
        this.serverStatusProperty = new SimpleStringProperty();
        this.mailBoxIdList = new ArrayList<>();
        this.currentUser = null;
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

    public void updateMails(List<Email> newMails, List<String> deleteIds) {
        boolean hasNew = newMails != null && !newMails.isEmpty();
        boolean hasDeleted = deleteIds != null && !deleteIds.isEmpty();

        if(!hasNew && !hasDeleted)
            return;

        Platform.runLater(() -> {
            Set<String>idsToRemove = new HashSet<>(deleteIds);
            mailBoxIdList.removeIf(idsToRemove::contains);
            emailList.removeIf(mail -> mail != null && idsToRemove.contains(mail.getId()));

            for(Email mail : newMails) {
                mailBoxIdList.add(mail.getId());
                emailList.add(mail);
            }
        });
    }


    public void deleteMailById(String id) {
        for(Email mail : emailList) {
            if(mail.getId().compareTo(id) == 0) {
                Platform.runLater(() -> deleteMail(mail));
                return;
            }
        }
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

    public List<String>getIdList() {
        return mailBoxIdList;
    }

    public void resetUserInterface() {
        this.currentUser = null;
        this.emailList.clear();
        this.mailBoxIdList.clear();
    }

    public void setServerStatus(String newStatus) {
        Platform.runLater(() -> setServerStatusProperty(newStatus));
    }
}