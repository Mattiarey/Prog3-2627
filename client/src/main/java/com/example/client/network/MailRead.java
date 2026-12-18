package com.example.client.network;

import com.example.client.model.DataModel;
import org.json.simple.JSONObject;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MailRead implements Runnable {
    private static final String READ_CODE = "600";

    private final String id;
    private final int port;
    private final DataModel dataModel;

    public MailRead(DataModel dataModel, int port, String id) {
        this.dataModel = dataModel;
        this.port = port;
        this.id = id;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void run() {
        try(Socket readSocket = new Socket("localhost", port);
             OutputStream outStream = readSocket.getOutputStream();
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            dataModel.setServerStatus("SERVER CONNECTED");

            JSONObject req = new JSONObject();
            req.put("op", READ_CODE);
            req.put("user", dataModel.getCurrentUser().trim());
            req.put("id", id.trim());
            out.println(req.toJSONString());
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}