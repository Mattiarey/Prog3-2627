package com.example.server.controller;

import com.example.server.model.Email;
import com.example.server.model.MailBox;
import com.example.server.model.DataModel;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

public class LogController {
    DataModel dataModel;

    @FXML
    private ListView<MailBox>inboxView;
    @FXML
    private ListView<String>mailView;
    @FXML
    private ListView<Text>serverLogView;

    public void setup(DataModel dataModel) {
        this.dataModel = dataModel;
        inboxView.setItems(dataModel.getSelectedInboxProperty());
        mailView.setItems(dataModel.getCurrentMailProperty());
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
        mailView.setPlaceholder(new Label("Seleziona una casella per visualizzare le mail"));
    }
}