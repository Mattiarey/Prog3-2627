package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import java.io.IOException;

public class InboxController implements DataModelAwareController {
    private DataModel dataModel;
    private ViewChanger viewChanger;
    private SocketClient socketClient;

    @FXML
    private ListView<Email>mailListView;
    @FXML
    private TextArea mailView;
    @FXML
    private Label actionStatusLabel;
    @FXML
    private Label serverStatusLabel;

    @Override
    public void setup(DataModel dataModel, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.viewChanger = viewChanger;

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

        socketClient = new SocketClient(dataModel);
        socketClient.pollingRequest();
        dataModel.setServerStatusProperty("SERVER CONNECTED");
    }

    @FXML
    private void onNewMessageButtonClick() {

    }

    @FXML
    private void onSendButtonClick() {
        socketClient.sendRequest();
        if(actionStatusLabel != null)
            actionStatusLabel.setText("Invio messaggio...");
    }

    @FXML
    private void onForwardButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail da inoltrare");
            return;
        }
        if(actionStatusLabel != null)
            actionStatusLabel.setText("Inoltro mail: " + selected);
    }

    @FXML
    private void onDeleteButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail da cancellare");
            return;
        }
        socketClient.deleteRequest();
        if(actionStatusLabel != null)
            actionStatusLabel.setText("Cancellazione mail...");
    }

    @FXML
    private void onExitButtonClick() throws IOException {
        dataModel.resetUser();
        viewChanger.setView("login.fxml", "Client - Login", 600, 500);
    }
}