package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MailSend implements Runnable {
    private static final String SEND_CODE = "300";

    private final Email sendingMail;
    private final DataModel dataModel;
    private final int port;
    private final JSONParser parser = new JSONParser();

    public MailSend(DataModel dataModel, int port, Email sendingMail) {
        this.dataModel = dataModel;
        this.port = port;
        this.sendingMail = sendingMail;
    }

    @Override
    public void run() {
        try(Socket sendSocket = new Socket("localhost", port);
             OutputStream outStream = sendSocket.getOutputStream();
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", SEND_CODE);
            req.put("messageId", sendingMail.getId());
            req.put("from", dataModel.getCurrentUser().trim());
            req.put("to", sendingMail.getTo().trim());
            req.put("cc", sendingMail.getCC().trim());
            req.put("subject", sendingMail.getSubject().trim());
            req.put("body", sendingMail.getBody().trim());
            req.put("isRead", false);
            out.println(req.toJSONString());
            dataModel.setServerStatus("SERVER CONNECTED");
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
            e.printStackTrace();
        }
    }
}