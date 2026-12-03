package com.example.server.controller;

import com.example.server.model.Email;
import com.example.server.model.MailBox;
import com.example.server.model.DataModel;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LogController {
    @FXML
    private ListView<MailBox>inboxView;
    @FXML
    private ListView<String>mailView;
    @FXML
    private ListView<Label>serverLogView;

    public void setup(DataModel dataModel) {
        inboxView.setItems(dataModel.getSelectedInboxProperty());
        mailView.setItems(dataModel.getCurrentMailProperty());
        mailView.setPlaceholder(new Label("Seleziona una casella per visualizzare le mail"));
        serverLogView.setItems(dataModel.getTerminalListProperty());
        dataModel.getCurrentMailProperty().bind(
                Bindings.createObjectBinding(
                        () -> {
                            MailBox selectedInbox = inboxView.getSelectionModel().getSelectedItem();
                            ObservableList<String>items = FXCollections.observableArrayList();
                            if(selectedInbox == null || selectedInbox.getMails() == null)
                                return items;
                            for(Email mail : selectedInbox.getMails()) {
                                items.add(mail.toString());
                            }
                            return items;
                        },
                        inboxView.getSelectionModel().selectedItemProperty()
                )
        );
    }
}