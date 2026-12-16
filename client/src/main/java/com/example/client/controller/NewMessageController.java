package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class NewMessageController implements DataModelAwareController {
    private DataModel dataModel;
    private SocketClient clientSocket;
    private ViewChanger viewChanger;

    @FXML
    private TextField toField;
    @FXML
    private TextField ccField;
    @FXML
    private TextField ccnField;
    @FXML
    private TextField subjectField;
    @FXML
    private TextArea bodyArea;

    @Override
    public void setup(DataModel dataModel, SocketClient clientSocket, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.clientSocket = clientSocket;
        this.viewChanger = viewChanger;
    }

    @FXML
    private void onSendClick() {
        String to = toField.getText() == null ? "" : toField.getText().trim();
        String cc = ccField.getText() == null ? "" : ccField.getText().trim();
        String ccn = ccnField.getText() == null ? "" : ccnField.getText().trim();
        String subject = subjectField.getText() == null ? "" : subjectField.getText().trim();
        String body = bodyArea.getText() == null ? "" : bodyArea.getText().trim();

        if(to.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Inserisci un destinatario.");
            alert.initOwner(getCurrentStage());
            alert.showAndWait();
            return;
        }

        if(subject.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Inserisci un Oggetto della Email.");
            alert.initOwner(getCurrentStage());
            alert.showAndWait();
            return;
        }

        if(body.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Inserisci del testo nella Email.");
            alert.initOwner(getCurrentStage());
            alert.showAndWait();
            return;
        }
        clientSocket.sendRequest(new Email(null, dataModel.getCurrentUser(), to, cc, ccn, subject, body, false));
        closeModal();
    }

    @FXML
    private void onCancelClick() {
        closeModal();
    }

    private Stage getCurrentStage() {
        if(toField != null && toField.getScene() != null && toField.getScene().getWindow() instanceof Stage s)
            return s;
        return viewChanger != null ? viewChanger.getStage() : null;
    }

    private void closeModal() {
        Stage currentStage = getCurrentStage();
        if(currentStage != null)
            currentStage.close();
    }

    public void prefill(String to, String cc, String subject, String body){
        toField.setText(to);
        ccField.setText(cc == null ? "" : cc);
        ccnField.setText("");
        subjectField.setText(subject);
        bodyArea.setText(body);
    }
}