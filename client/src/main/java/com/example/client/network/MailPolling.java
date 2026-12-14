package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MailPolling implements Runnable {
    private static final String POLLING_CODE = "200";

    private final DataModel dataModel;
    private final int port;
    private final JSONParser parser = new JSONParser();

    public MailPolling(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {
        String user = dataModel.getCurrentUser().trim();
        if(user.isEmpty())
            return;

        try(Socket pollingSocket = new Socket("localhost", port);
             InputStream inStream = pollingSocket.getInputStream();
             OutputStream outStream = pollingSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", POLLING_CODE);
            req.put("user", user);
            req.put("id", dataModel.getLastIdReceived());
            out.println(req.toJSONString());

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            JSONObject res = (JSONObject) parser.parse(in.nextLine());
            if("404".equals(res.get("status")))
                return;

            List<Email>responseList = extractEmails(res);
            dataModel.updateMails(responseList);
            dataModel.setServerStatus("SERVER CONNECTED");
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }

    private List<Email>extractEmails(JSONObject res) {
        List<Email>result = new ArrayList<>();
        JSONArray mails = (JSONArray) res.get("mails");
        if(mails == null)
            return result;

        for(Object obj : mails) {
            JSONObject item = (JSONObject) obj;
            String mailId = (String) item.get("id");
            String from = (String) item.get("from");
            String to = (String) item.get("to");
            String cc = (String) item.get("cc");
            String subject = (String) item.get("subject");
            String body = (String) item.get("body");
            boolean isRead = Boolean.parseBoolean(item.get("isRead").toString());
            result.add(new Email(mailId, from, to, cc, subject, body, isRead));
        }

        return result;
    }
}