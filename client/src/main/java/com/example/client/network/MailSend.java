package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Pattern;

public class MailSend implements Runnable {
    private static final String SEND_CODE = "300";
    private static final Pattern SAFE_FIELD_PATTERN = Pattern.compile("^[^|\\r\\n]*$");
    private final Email sendingMail;

    private final DataModel dataModel;
    private final int port;

    public MailSend(DataModel dataModel, int port, Email sendingMail) {
        this.dataModel = dataModel;
        this.port = port;
        this.sendingMail = sendingMail;
    }

    @Override
    public void run() {
        String from  = dataModel.getCurrentUser().trim();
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

        try(Socket sendSocket = new Socket("localhost", port);
             InputStream inStream = sendSocket.getInputStream();
             OutputStream outStream = sendSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            String payload = String.join("|",
                    SEND_CODE,
                    id,
                    from,
                    to,
                    cc,
                    subject,
                    body,
                    String.valueOf(isRead)
            );
            out.println(payload);

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            String response = in.nextLine().trim();
            dataModel.setServerStatus("SERVER CONNECTED");
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
            System.out.println(e.getMessage());
        }
    }
}