package com.example.client.model;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class DataModel {
    private final ObservableList<Email>emailList;
    private final SimpleStringProperty currentMailProperty;
    private final SimpleStringProperty serverStatusProperty;
    private String currentUser;
    private String lastIdReceived;

    public DataModel() {
        this.emailList = FXCollections.observableArrayList();
        this.currentMailProperty = new SimpleStringProperty();
        this.serverStatusProperty = new SimpleStringProperty();
        this.lastIdReceived = "0";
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

    public void updateMails(List<Email>newMails) {
        Platform.runLater(() -> emailList.addAll(newMails));
        lastIdReceived = newMails.getLast().getId();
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