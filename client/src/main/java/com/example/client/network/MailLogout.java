package com.example.client.network;

import com.example.client.model.DataModel;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Pattern;

public class MailLogout implements Runnable {
    private static final String LOGOUT_CODE = "500";
    private static final Pattern USER_PATTERN = Pattern.compile("^[^|\\s]+$");

    private final DataModel dataModel;
    private final int port;

    public MailLogout(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {
        String rawUser = dataModel.getCurrentUser();
        if(rawUser == null || rawUser.isBlank()) {
            dataModel.resetInterface();
            return;
        }

        String cleanUser = rawUser.trim();
        if(!USER_PATTERN.matcher(cleanUser).matches())
            return;

        try(Socket logoutSocket = new Socket("localhost", port);
             InputStream inStream = logoutSocket.getInputStream();
             OutputStream outStream = logoutSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            out.println(LOGOUT_CODE + "|" + cleanUser);

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            String response = in.nextLine().trim();
            dataModel.setServerStatus("SERVER CONNECTED");

            if(LOGOUT_CODE.equals(response))
                dataModel.resetInterface();
        }
        catch (Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}