package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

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
        String from = dataModel.getCurrentUser().trim();
        String to = sendingMail.getTo().trim();
        String cc = sendingMail.getCC() == null ? "" : sendingMail.getCC().trim();
        String subject = sendingMail.getSubject().trim();
        String body = sendingMail.getBody().trim();
        String id = sendingMail.getId();
        boolean isRead = sendingMail.getIsRead();

        if(!SAFE_FIELD_PATTERN.matcher(from).matches()
                || !SAFE_FIELD_PATTERN.matcher(to).matches()
                || !SAFE_FIELD_PATTERN.matcher(cc).matches()
                || !SAFE_FIELD_PATTERN.matcher(subject).matches()
                || !SAFE_FIELD_PATTERN.matcher(body).matches()) {
            return;
        }

        try (Socket sendSocket = new Socket("localhost", port);
             InputStream inStream = sendSocket.getInputStream();
             OutputStream outStream = sendSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", SEND_CODE);
            req.put("messageId", id);
            req.put("from", from);
            req.put("to", to);
            req.put("cc", cc);
            req.put("subject", subject);
            req.put("body", body);
            req.put("isRead", isRead);
            out.println(req.toJSONString());

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            JSONObject res = (JSONObject) parser.parse(in.nextLine());
            dataModel.setServerStatus("SERVER CONNECTED");

            if(!SEND_CODE.equals(res.get("status"))) {
                System.err.println("Invio fallito lato server, status: " + res.get("status"));
            }
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
            e.printStackTrace();
        }
    }
}