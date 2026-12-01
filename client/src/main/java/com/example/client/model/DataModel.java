package com.example.client.model;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class DataModel {
    private final ObservableList<Email>emailList;
    private final SimpleStringProperty currentMailProperty;
    private String currentUser;

    public DataModel() {
        this.emailList = FXCollections.observableArrayList();
        this.currentMailProperty = new SimpleStringProperty();
        this.currentUser = null;
    }

    public ObservableList<Email>getInboxListProperty() {
        return emailList;
    }

    public SimpleStringProperty getCurrentMailProperty() {
        return currentMailProperty;
    }

    public void updateMails(List<Email>newMails) {
        Platform.runLater(() -> emailList.setAll(newMails));
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public void resetUser() {
        this.currentUser = null;
        this.emailList.clear();
        this.currentMailProperty.set("");
    }
}