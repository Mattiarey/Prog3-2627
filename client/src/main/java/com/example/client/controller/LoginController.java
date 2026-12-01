package com.example.client.controller;

import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import com.example.client.model.DataModel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class LoginController implements DataModelAwareController {
    private DataModel dataModel;
    private ViewChanger viewChanger;
    private static final Pattern EMAIL_REGEX = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public void setup(DataModel dataModel, ViewChanger viewChanger) {
        this.dataModel = dataModel;
        this.viewChanger = viewChanger;
    }

    @FXML
    private TextField emailField;
    @FXML
    private Button loginButton;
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

        SocketClient loginSocket = new SocketClient(dataModel);
        loginSocket.loginRequest(email);
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if(dataModel.getCurrentUser() == null) {
            feedbackLabel.setText("The email does not exist!");
            return;
        }

        feedbackLabel.setText("");
        viewChanger.setView("inbox.fxml", "Client - Posta in arrivo", 600, 500);
    }
}
