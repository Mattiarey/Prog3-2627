package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MailPolling implements Runnable {
    private final DataModel dataModel;
    private final int port;

    public MailPolling(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {
        try(Socket pollingSocket = new Socket("localhost", port);
            InputStream inStream = pollingSocket.getInputStream();
            OutputStream outStream = pollingSocket.getOutputStream();
            Scanner in = new Scanner(inStream);
            PrintWriter out = new PrintWriter(outStream, true))
        {
            String currentUser = dataModel.getCurrentUser();
            out.println("200");
            out.println(currentUser);

            if(!in.hasNextLine())
                return;

            String response = in.nextLine();
            if(!response.equals("404")) {
                List<Email>responseList = extractEmailsFromResponse(response);
                dataModel.updateMails(responseList);
                dataModel.setServerStatus("SERVER CONNECTED");
            }
        } catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }

    private List<Email>extractEmailsFromResponse(String response) {
        List<Email>result = new ArrayList<>();
        if(response == null || response.isBlank())
            return result;

        String[] rawEmails = response.split(";");
        for(String rawEmail : rawEmails) {
            if(rawEmail.isBlank())
                continue;

            String[]fields = rawEmail.split("\\|", -1);
            String id = fields[0];
            String from = fields[1];
            String to = fields[2];
            String subject = fields[3];
            String body = fields[4];
            boolean isRead = Boolean.parseBoolean(fields[5]);
            result.add(new Email(id, from, to, subject, body, isRead));
        }
        return result;
    }
}