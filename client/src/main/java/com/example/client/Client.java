package com.example.client;

import com.example.client.model.DataModel;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;
import javafx.application.Application;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;

public class Client {
    public static void main(String[] args) {
            Application.launch(StartClient.class, args);
    }

    public static class StartClient extends Application {
        @Override
        public void start(Stage stage) {
            DataModel dataModel = new DataModel();
            SocketClient socketClient = new SocketClient(dataModel, findPort());
            ViewChanger viewChanger = new ViewChanger(stage, dataModel, socketClient);
            stage.setResizable(false);
            stage.setOnCloseRequest(event -> {socketClient.shutdown();});
            viewChanger.setView("login.fxml", "Client - Login", 700, 500);
        }

        private static int findPort() {
            Path path = Path.of("src/main/resources/config/port.txt");
            String content = "";
            try {
                content = Files.readString(path).trim();
            }
            catch(Exception e) {
                System.out.println("Impossible to start the client, port not found!");
                System.exit(0);
            }
            return Integer.parseInt(content);
        }
    }
}
