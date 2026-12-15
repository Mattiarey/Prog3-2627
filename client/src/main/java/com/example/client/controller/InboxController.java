package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;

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
        mailListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> sendReadEmails(mailListView, newVal));

        mailListView.setCellFactory(lv -> new ListCell<Email>() {
            @Override
            protected void updateItem(Email item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("mail-letta", "mail-non-letta");

                if(empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                setText(item.getSubject());

                if(item.getIsRead())
                    getStyleClass().add("mail-letta");
                else
                    getStyleClass().add("mail-non-letta");
            }
        });

        socket.pollingRequest();
        dataModel.setServerStatusProperty("SERVER CONNECTED");
    }

    private void sendReadEmails(ListView<Email>view, Email newVal) {
        if(newVal != null && !newVal.getIsRead()) {
            socket.mailReadRequest(newVal.getId());
            newVal.setIsRead(true);

            int index = view.getItems().indexOf(newVal);
            if(index >= 0)
                view.getItems().set(index, newVal);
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
        viewChanger.openComposeView(
                "",                                  //To
                "",                                     //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody()    //Body
        );
    }

    @FXML
    private void onReplyButtonClick()
    {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail a cui rispondere");
            return;
        }

        viewChanger.openComposeView(
                selected.getFrom(),                     //To
                "",                                     //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody()    //Body
        );
    }

    @FXML
    private void onReplyAllButtonClick()
    {
        Email selected = mailListView.getSelectionModel().getSelectedItem();
        if(selected == null) {
            if(actionStatusLabel != null)
                actionStatusLabel.setText("Seleziona una mail a cui rispondere");
            return;
        }
        viewChanger.openComposeView(
                selected.getFrom(),                     //To
                selected.getCC(),                       //CC
                "Re: " + selected.getSubject(),         //Oggetto
                "\n ------- \n" + selected.getBody()    //Body
        );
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