package com.example.client.network;

import com.example.client.model.DataModel;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MailLogout implements Runnable {
    private static final String LOGOUT_CODE = "500";

    private final DataModel dataModel;
    private final int port;
    private final JSONParser parser = new JSONParser();

    public MailLogout(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {
        try(Socket logoutSocket = new Socket("localhost", port);
             OutputStream outStream = logoutSocket.getOutputStream();
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", LOGOUT_CODE);
            req.put("user", dataModel.getCurrentUser().trim());
            out.println(req.toJSONString());
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}