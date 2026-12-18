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

    public DataModel() {
        this.emailList = FXCollections.observableArrayList();
        this.currentMailProperty = new SimpleStringProperty();
        this.serverStatusProperty = new SimpleStringProperty();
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

    public void updateMails(List<Email>newMails, List<String>deleteIds) {
        boolean hasNew = newMails != null && !newMails.isEmpty();
        boolean hasDeleted = deleteIds != null && !deleteIds.isEmpty();

        if(!hasNew && !hasDeleted)
            return;

        Platform.runLater(() -> {
            if(hasDeleted) {
                Set<String>idsToRemove = new HashSet<>(deleteIds);
                emailList.removeIf(mail -> mail != null && idsToRemove.contains(mail.getId()));
            }

            if(hasNew) {
                for(Email mail : newMails) {
                    if(mail != null)
                        emailList.add(mail);
                }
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
        List<String>ids = new ArrayList<>();
        for(Email mail : emailList) {
            if(mail != null && mail.getId() != null)
                ids.add(mail.getId());
        }
        return ids;
    }

    public void resetUserInterface() {
        this.currentUser = null;
        this.emailList.clear();
    }

    public void setServerStatus(String newStatus) {
        Platform.runLater(() -> setServerStatusProperty(newStatus));
    }
}