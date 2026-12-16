package com.example.server;

import com.example.server.controller.LogController;
import com.example.server.model.DataModel;
import com.example.server.model.Persistency;
import com.example.server.network.SocketServer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Server {
    public static void main(String[] args) {
        Application.launch(StartServer.class, args);
    }

    public static class StartServer extends Application {
        @Override
        public void start(Stage stage) throws IOException {
            FXMLLoader fxmlLoader = new FXMLLoader(Server.class.getResource("checkingAccounts.fxml"));
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(fxmlLoader.load(), bounds.getWidth() * 0.8, bounds.getHeight() * 0.8);
            stage.setTitle("Server - Console di LOG");
            stage.setScene(scene);
            stage.setOnCloseRequest(event -> { SocketServer.shutdown(); });
            DataModel dataModel = new DataModel();
            Persistency persistency = new Persistency("src/main/resources/mailbox");
            dataModel.initializeData(persistency);
            LogController controller = fxmlLoader.getController();
            controller.setup(dataModel);
            stage.show();
            int numThread = dataModel.getMailBoxSize() != 0 ? numThread = dataModel.getMailBoxSize() * 2 : 8;
            SocketServer welcomeSocket = new SocketServer(numThread, findPort(), dataModel);
            new Thread(welcomeSocket::startSocket, "welcomeSocket").start();
        }

        private static int findPort() {
            Path path = Path.of("src/main/resources/config/port.txt");
            try {
                String content = Files.readString(path).trim();
                return Integer.parseInt(content);
            }
            catch(Exception e) {
                e.printStackTrace();
                return 0;
            }
        }
    }
}