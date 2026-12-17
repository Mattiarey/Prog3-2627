package com.example.client.controller;

import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import com.example.client.model.DataModel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class LoginController implements DataModelAwareController {
    private DataModel dataModel;
    private SocketClient socket;
    private ViewChanger viewChanger;
    private static final Pattern EMAIL_REGEX = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public void setup(DataModel dataModel, SocketClient socket, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.socket = socket;
        this.viewChanger = viewChanger;
    }

    @FXML
    private TextField emailField;
    @FXML
    private Label feedbackLabel;

    @FXML
    private void onLoginButtonClick() throws IOException {
        if(emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            feedbackLabel.setText("Insert an email!");
            return;
        }

        String email = emailField.getText().trim();
        Matcher matcher = EMAIL_REGEX.matcher(email);
        if(!matcher.matches()) {
            feedbackLabel.setText("Invalid email!");
            return;
        }

        socket.setupExecutor();
        boolean isAccountPresent;
        try {
            isAccountPresent = socket.loginRequest(email);
        }
        catch(ExecutionException e) {
            feedbackLabel.setText("The server is not responding! Please try again later.");
            return;
        }
        catch(InterruptedException e) {
            System.out.println(e.getMessage());
            return;
        }

        if(!isAccountPresent) {
            feedbackLabel.setText("The email is not present on the server!");
            return;
        }

        dataModel.setCurrentUser(email);
        feedbackLabel.setText("");
        viewChanger.setView("inbox.fxml", "Client - Posta in arrivo", 600, 500);
    }

    @FXML
    private void onRegisterButtonClick() {

    }
}
