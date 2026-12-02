package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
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
    private Label statusLabel;

    @Override
    public void setup(DataModel dataModel, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.viewChanger = viewChanger;
        mailListView.setItems(dataModel.getInboxListProperty());
        mailView.textProperty().bind(dataModel.getCurrentMailProperty());
        socketClient = new SocketClient(dataModel);
        socketClient.pollingRequest();
    }

    @FXML
    private void onSendButtonClick() {
        socketClient.sendRequest();
        if(statusLabel != null)
            statusLabel.setText("Invio messaggio...");
    }

    @FXML
    private void onForwardButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(statusLabel != null)
                statusLabel.setText("Seleziona una mail da inoltrare");
            return;
        }
        if(statusLabel != null)
            statusLabel.setText("Inoltro mail: " + selected);
    }

    @FXML
    private void onDeleteButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(statusLabel != null)
                statusLabel.setText("Seleziona una mail da cancellare");
            return;
        }
        socketClient.deleteRequest();
        if(statusLabel != null)
            statusLabel.setText("Cancellazione mail...");
    }

    @FXML
    private void onExitButtonClick() throws IOException {
        dataModel.resetUser();
        viewChanger.setView("login.fxml", "Client - Login", 600, 500);
    }
}