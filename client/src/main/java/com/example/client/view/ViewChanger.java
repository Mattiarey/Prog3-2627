package com.example.client.view;

import com.example.client.controller.DataModelAwareController;
import com.example.client.model.DataModel;
import com.example.client.network.SocketClient;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class ViewChanger {
    private final Stage stage;
    private final DataModel dataModel;
    private final SocketClient clientSocket;

    public ViewChanger(Stage stage, DataModel dataModel, SocketClient clientSocket) {
        this.stage = stage;
        this.dataModel = dataModel;
        this.clientSocket = clientSocket;
    }

    public void setView(String fxmlFileName, String title, double width, double height) {
        try {
            URL fxmlUrl = ViewChanger.class.getResource("/com/example/client/" + fxmlFileName);
            if(fxmlUrl == null)
                throw new IOException("File FXML non trovato: " + fxmlFileName);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Object controller = loader.getController();
            if(controller instanceof DataModelAwareController awareController)
                awareController.setup(dataModel, clientSocket, this);

            Scene scene = new Scene(root, width, height);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        }
        catch(IOException e) {
            e.printStackTrace();
        }
    }

    public Stage openModalView(String fxmlFileName, String title, double width, double height) {
        try {
            URL fxmlUrl = ViewChanger.class.getResource("/com/example/client/" + fxmlFileName);
            if(fxmlUrl == null)
                throw new IOException("File FXML non trovato: " + fxmlFileName);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Stage modalStage = new Stage();
            modalStage.setTitle(title);
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(stage);

            Object controller = loader.getController();
            if(controller instanceof DataModelAwareController awareController)
                awareController.setup(dataModel, clientSocket, this);

            Scene scene = new Scene(root, width, height);
            modalStage.setScene(scene);
            modalStage.showAndWait();
            return modalStage;
        }
        catch(IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Stage getStage() {
        return stage;
    }
}