package com.example.client.network;

import com.example.client.model.DataModel;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MailDelete implements Runnable {
    private static final String DELETE_CODE = "400";

    private final DataModel dataModel;
    private final int port;
    private final String id;
    private final JSONParser parser;

    public MailDelete(DataModel dataModel, int port, String id) {
        this.dataModel = dataModel;
        this.port = port;
        this.id = id;
        parser = new JSONParser();
    }

    @SuppressWarnings("unchecked")
    @Override
    public void run() {
        try(Socket deleteSocket = new Socket("localhost", port);
             InputStream inStream = deleteSocket.getInputStream();
             OutputStream outStream = deleteSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            dataModel.setServerStatus("SERVER CONNECTED");

            JSONObject req = new JSONObject();
            req.put("op", DELETE_CODE);
            req.put("deleteMessageId", id.trim());
            req.put("deleteFrom", dataModel.getCurrentUser().trim());
            out.println(req.toJSONString());

            JSONObject res = (JSONObject) parser.parse(in.nextLine());
            if("404".equals(res.get("status"))) {
                dataModel.setServerStatus("Cannot delete the email because it is not listed on the server!");
                return;
            }
            dataModel.deleteMailById(id);
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
            Platform.runLater(() -> {
                Alert alert = new Alert(
                        Alert.AlertType.WARNING,
                        "Cannot delete the email because the server is off."
                );
                alert.showAndWait();
            });
        }
    }
}