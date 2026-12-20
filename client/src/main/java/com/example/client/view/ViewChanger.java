package com.example.client.view;

import com.example.client.controller.DataModelAwareController;
import com.example.client.controller.NewMessageController;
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
                throw new IOException("FXML File not found: " + fxmlFileName);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Object controller = loader.getController();
            if(controller instanceof DataModelAwareController awareController)
                awareController.setup(dataModel, clientSocket, this);

            Scene scene = new Scene(root, width, height);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        }
        catch(IOException e) {
            System.out.println("Error while opening the new view");
        }
    }

    public void openModalView(String fxmlFileName, String title, double width, double height) {
        try {
            URL fxmlUrl = ViewChanger.class.getResource("/com/example/client/" + fxmlFileName);
            if(fxmlUrl == null)
                throw new IOException("FXML File not found: " + fxmlFileName);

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
            modalStage.setResizable(false);
            modalStage.showAndWait();
        }
        catch(IOException e) {
            System.out.println("Error while opening the Modal view");
        }
    }

    public void openComposeView(String to, String cc, String subject, String body, Boolean isReply) {
        try {
            URL fxmlUrl = ViewChanger.class.getResource("/com/example/client/newMessage.fxml");
            if(fxmlUrl == null)
                throw new IOException("FXML File not found: newMessage.fxml");

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            NewMessageController controller = loader.getController();
            controller.setup(dataModel, clientSocket, this);
            controller.prefill(to, cc, subject, body);
            controller.setReplyReadonly(isReply);

            Stage modalStage = new Stage();
            modalStage.setTitle("New Message");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(stage);
            modalStage.setScene(new Scene(root, 714, 500));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        }
        catch(IOException e) {
            System.out.println("Error while opening the Compose view");
        }
    }
    public Stage getStage() {
        return stage;
    }
}