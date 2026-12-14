package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import java.io.IOException;

public class InboxController implements DataModelAwareController {
    private SocketClient socket;
    private ViewChanger viewChanger;
    private DataModel dataModel;

    @FXML
    private ListView<Email>mailListView;
    @FXML
    private TextArea mailView;
    @FXML
    private Label actionStatusLabel;
    @FXML
    private Label serverStatusLabel;

    @Override
    public void setup(DataModel dataModel, SocketClient socket, ViewChanger viewChanger) {
        this.viewChanger = viewChanger;
        this.socket = socket;
        this.dataModel = dataModel;

        mailListView.setItems(dataModel.getInboxListProperty());
        mailView.textProperty().bind(dataModel.getCurrentMailProperty());
        serverStatusLabel.textProperty().bind(dataModel.getServerStatusProperty());
        dataModel.getCurrentMailProperty().bind(
                Bindings.createStringBinding(
                        () -> {
                            Email selectedMail = mailListView.getSelectionModel().getSelectedItem();
                            if(selectedMail != null)
                                return selectedMail.getBody();
                            else
                                return "";
                        },
                        mailListView.getSelectionModel().selectedItemProperty()
                )
        );
        mailListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> sendReadEmails(newVal));

        socket.pollingRequest();
        dataModel.setServerStatusProperty("SERVER CONNECTED");
    }

    private void sendReadEmails(Email newVal) {
        if(newVal != null) {
            if(!newVal.getIsRead())
                socket.mailReadRequest(newVal.getId());
                newVal.setIsRead(true);
        }
    }

    @FXML
    private void onNewMessageButtonClick() {
        viewChanger.openModalView("newMessage.fxml", "Nuovo messaggio", 520, 420);
    }

    @FXML
    private void onForwardButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail da inoltrare");
            return;
        }
        if(actionStatusLabel != null) {
            socket.sendRequest(selected);
            actionStatusLabel.setText("Inoltro mail: " + selected);
        }
    }

    @FXML
    private void onDeleteButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail da cancellare");
            return;
        }
        socket.deleteRequest(selected.getId());
        if(actionStatusLabel != null)
            actionStatusLabel.setText("Cancellazione mail...");
    }

    @FXML
    private void onExitButtonClick() {
        socket.logoutRequest();
        viewChanger.setView("login.fxml", "Client - Login", 600, 500);
        dataModel.resetUserInterface();
    }
}