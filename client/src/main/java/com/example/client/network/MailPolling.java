package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class MailPolling implements Runnable {
    private static final String POLLING_CODE = "200";
    private static final Pattern USER_PATTERN = Pattern.compile("^[^|\\s]+$");

    private final DataModel dataModel;
    private final int port;

    public MailPolling(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {
        String user = dataModel.getCurrentUser().trim();
        String id = dataModel.getLastIdReceived();

        if(!USER_PATTERN.matcher(user).matches())
            return;

        try (Socket pollingSocket = new Socket("localhost", port);
             InputStream inStream = pollingSocket.getInputStream();
             OutputStream outStream = pollingSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            out.println(POLLING_CODE + "|" + user + "|" + id);

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            String response = in.nextLine();
            if("404".equals(response.trim()))
                return;

            List<Email>responseList = extractEmailsFromResponse(response);
            dataModel.updateMails(responseList);
            dataModel.setServerStatus("SERVER CONNECTED");
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }

    private List<Email>extractEmailsFromResponse(String response) {
        List<Email>result = new ArrayList<>();
        if(response == null || response.isBlank())
            return result;

        String[]rawEmails = response.split(";");
        for(String rawEmail : rawEmails) {
            if(rawEmail.isBlank())
                continue;

            String[]fields = rawEmail.split("\\|", -1);
            if(fields.length < 7)
                continue;

            String id = fields[0];
            String from = fields[1];
            String to = fields[2];
            String cc = fields[3];
            String subject = fields[4];
            String body = fields[5];
            boolean isRead = Boolean.parseBoolean(fields[6].trim());
            result.add(new Email(id, from, to, cc, subject, body, isRead));
        }
        return result;
    }
}