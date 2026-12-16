package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class MailSend implements Runnable {
    private static final String SEND_CODE = "300";

    private final Email sendingMail;
    private final DataModel dataModel;
    private final int port;
    private final JSONParser parser;

    public MailSend(DataModel dataModel, int port, Email sendingMail) {
        this.dataModel = dataModel;
        this.port = port;
        this.sendingMail = sendingMail;
        parser = new JSONParser();
    }

    @Override
    public void run() {
        try(Socket sendSocket = new Socket("localhost", port);
            InputStream inStream = sendSocket.getInputStream();
            OutputStream outStream = sendSocket.getOutputStream();
            Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);

            PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            dataModel.setServerStatus("SERVER CONNECTED");

            JSONObject req = new JSONObject();
            req.put("op", SEND_CODE);
            req.put("messageId", sendingMail.getId());
            req.put("from", dataModel.getCurrentUser().trim());
            req.put("to", parseAddresses(sendingMail.getTo()));
            req.put("cc", parseAddresses(sendingMail.getCC()));
            req.put("ccn", parseAddresses(sendingMail.getCCn()));
            req.put("subject", sendingMail.getSubject().trim());
            req.put("body", sendingMail.getBody().trim());
            req.put("isRead", false);
            out.println(req.toJSONString());

            JSONObject res = (JSONObject) parser.parse(in.nextLine());
            if("404".equals(res.get("status"))) {
                Platform.runLater(() -> {
                    Alert alert = new Alert(
                            Alert.AlertType.WARNING,
                            "Impossibile inviare una mail\nDestinatario non presente sul server!"
                    );
                    alert.showAndWait();
                });
            }
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
            Platform.runLater(() -> {
                Alert alert = new Alert(
                        Alert.AlertType.WARNING,
                        "Impossibile inviare una mail\nServer non attivo!"
                );
                alert.showAndWait();
            });
        }
    }

    private JSONArray parseAddresses(String text){
        JSONArray addresses = new JSONArray();

        if(text == null)
            return addresses;

        for(String part : text.split(",")){
            String address = part.trim();

            if(!address.isEmpty() && !addresses.contains(address))
                addresses.add(address);
        }

        return addresses;
    }
}