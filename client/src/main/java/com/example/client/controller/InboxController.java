package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;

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
    @FXML
    private Label userLabel;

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

        mailListView.setCellFactory(lv -> new ListCell<Email>() {
            @Override
            protected void updateItem(Email item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("mail-read", "mail-non-read");

                if(empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                setText(item.getSubject());

                if(item.getIsRead())
                    getStyleClass().add("mail-read");
                else
                    getStyleClass().add("mail-non-read");
            }
        });

        userLabel.setText(dataModel.getCurrentUser());
        socket.pollingRequest();
        dataModel.setServerStatusProperty("SERVER CONNECTED");
    }

    @FXML
    private void onNewMessageButtonClick() {
        viewChanger.openModalView("newMessage.fxml", "New Mail", 520, 420);
    }

    @FXML
    private void onForwardButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Select an email to forward first!");
            return;
        }
        viewChanger.openComposeView(
                "",                                  //To
                "",                                     //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody(),    //Body
                false
        );
    }

    @FXML
    private void onReplyButtonClick()
    {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Select an email to reply to first!");
            return;
        }

        viewChanger.openComposeView(
                selected.getFrom(),                     //To
                "",                                     //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody(),    //Body
                true
        );
    }

    @FXML
    private void onReplyAllButtonClick()
    {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Select an email to reply to first!");
            return;
        }
        viewChanger.openComposeView(
                selected.getFrom(),                     //To
                selected.getCC(),                       //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody(),    //Body
                false
        );
    }

    @FXML
    private void onDeleteButtonClick() {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Select an email to delete first!");
            return;
        }
        socket.deleteRequest(selected.getId());
    }

    @FXML
    private void onExitButtonClick() {
        socket.logoutRequest();
        viewChanger.setView("login.fxml", "Client - Login", 600, 500);
        dataModel.resetUserInterface();
    }

    private void sendReadEmails(Email newVal) {
        if(newVal != null && !newVal.getIsRead()) {
            socket.mailReadRequest(newVal.getId());
            newVal.setIsRead(true);
        }
    }
}