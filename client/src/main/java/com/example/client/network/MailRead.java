package com.example.client.network;

import com.example.client.model.DataModel;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MailRead implements Runnable {
    private static final String READ_CODE = "600";

    private final String id;
    private final int port;
    private final DataModel dataModel;
    private final JSONParser parser = new JSONParser();

    public MailRead(DataModel dataModel, int port, String id) {
        this.dataModel = dataModel;
        this.port = port;
        this.id = id;
    }

    @Override
    public void run() {
        try(Socket readSocket = new Socket("localhost", port);
             OutputStream outStream = readSocket.getOutputStream();
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", READ_CODE);
            req.put("user", dataModel.getCurrentUser().trim());
            req.put("id", id.trim());
            out.println(req.toJSONString());
            dataModel.setServerStatus("SERVER CONNECTED");
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}