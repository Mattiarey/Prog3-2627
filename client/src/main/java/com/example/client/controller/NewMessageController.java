package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

public class NewMessageController implements DataModelAwareController {
    private DataModel dataModel;
    private SocketClient clientSocket;
    private ViewChanger viewChanger;

    @FXML
    private TextField toField;
    @FXML
    private Label ccLabel;
    @FXML
    private TextField ccField;
    @FXML
    private Label bccLabel;
    @FXML
    private TextField ccnField;
    @FXML
    private ToggleButton ccToggle;
    @FXML
    private ToggleButton bccToggle;
    @FXML
    private TextField subjectField;
    @FXML
    private TextArea bodyArea;
    @FXML
    private Label charCountLabel;

    @Override
    public void setup(DataModel dataModel, SocketClient clientSocket, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.clientSocket = clientSocket;
        this.viewChanger = viewChanger;

        charCountLabel.textProperty().bind(
                Bindings.createStringBinding(() -> {
                    String text = bodyArea.getText();
                    int count = (text == null) ? 0 : text.length();
                    return count + (count == 1 ? " character" : " characters");
                }, bodyArea.textProperty())
        );
    }

    @FXML
    private void onSendClick() {
        String to = toField.getText() == null ? "" : toField.getText().trim();
        String cc = ccField.getText() == null ? "" : ccField.getText().trim();
        String ccn = ccnField.getText() == null ? "" : ccnField.getText().trim();
        String subject = subjectField.getText() == null ? "" : subjectField.getText().trim();
        String body = bodyArea.getText() == null ? "" : bodyArea.getText().trim();

        if(to.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please enter the email recipient.");
            alert.initOwner(getCurrentStage());
            alert.showAndWait();
            return;
        }

        if(subject.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please enter the email subject.");
            alert.initOwner(getCurrentStage());
            alert.showAndWait();
            return;
        }

        if(body.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please enter the email body.");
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

    @FXML
    private void onToggleCc() {
        boolean show = ccToggle.isSelected();
        setCcExpanded(show, ccField.getText(), show);
    }

    @FXML
    private void onToggleBcc() {
        boolean show = bccToggle.isSelected();
        setBccExpanded(show, ccnField.getText(), show);
    }

    private void setCcExpanded(boolean show, String value, boolean focusField) {
        ccToggle.setSelected(show);
        ccLabel.setVisible(show);
        ccLabel.setManaged(show);
        ccField.setVisible(show);
        ccField.setManaged(show);

        if(show) {
            if(value != null)
                ccField.setText(value);
            if(focusField)
                ccField.requestFocus();
        }
        else
            ccField.clear();
    }

    private void setBccExpanded(boolean show, String value, boolean focusField) {
        bccToggle.setSelected(show);
        bccLabel.setVisible(show);
        bccLabel.setManaged(show);
        ccnField.setVisible(show);
        ccnField.setManaged(show);

        if(show) {
            if(value != null)
                ccnField.setText(value);
            if(focusField)
                ccnField.requestFocus();
        }
        else
            ccnField.clear();
    }

    private Stage getCurrentStage() {
        if(toField != null && toField.getScene() != null && toField.getScene().getWindow() instanceof Stage s)
            return s;
        return viewChanger != null ? viewChanger.getStage() : null;
    }

    private void updateCharCount(String text) {
        int count = (text == null) ? 0 : text.length();
        charCountLabel.setText(count + (count == 1 ? " character" : " characters"));
    }

    private void closeModal() {
        Stage currentStage = getCurrentStage();
        if(currentStage != null)
            currentStage.close();
    }

    public void prefill(String to, String cc, String subject, String body) {
        toField.setText(to == null ? "" : to);
        subjectField.setText(subject == null ? "" : subject);
        bodyArea.setText(body == null ? "" : body);

        boolean hasCc = cc != null && !cc.isBlank();
        setCcExpanded(hasCc, hasCc ? cc : "", false);
        setBccExpanded(false, "", false);
    }
    public void setReplyReadonly(Boolean isReply){
        if (toField != null) {
            toField.setEditable(!isReply);
            if (isReply) {
                toField.setStyle("-fx-opacity: 0.85; -fx-background-color: #eeeeee;");
            }
        }
    }
}
