package com.example.client.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class DataModel {
    private final ObservableList<Email>emailList;
    private SimpleStringProperty currentMailProperty;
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

    public void updateMails(ArrayList<Email>emailList) {
        getInboxListProperty().addAll(emailList);
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;
    }

    public String getCurrentUser() {
        return currentUser;
    }


}