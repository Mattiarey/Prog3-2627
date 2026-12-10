package com.example.client.network;

import com.example.client.model.DataModel;
import javafx.application.Platform;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Pattern;

public class MailDelete implements Runnable {
    private static final String DELETE_CODE = "400";
    private static final Pattern SAFE_FIELD_PATTERN = Pattern.compile("^[^|\\r\\n]+$");

    private final DataModel dataModel;
    private final int port;
    private final String id;

    public MailDelete(DataModel dataModel, int port, String id) {
        this.dataModel = dataModel;
        this.port = port;
        this.id = id;
    }

    @Override
    public void run() {
        String fromDelete = dataModel.getCurrentUser().trim();
        String idDelete = id.trim();

        if(!SAFE_FIELD_PATTERN.matcher(fromDelete).matches() || !SAFE_FIELD_PATTERN.matcher(idDelete).matches())
            return;

        try(Socket deleteSocket = new Socket("localhost", port);
             InputStream inStream = deleteSocket.getInputStream();
             OutputStream outStream = deleteSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            String payload = String.join("|", DELETE_CODE, id, fromDelete);
            out.println(payload);

            if(!in.hasNextLine()) {
                dataModel.setServerStatus("SERVER DISCONNECTED");
                return;
            }

            String response = in.nextLine().trim();
            dataModel.setServerStatus("SERVER CONNECTED");

            if(DELETE_CODE.equals(response)) {
                dataModel.deleteMailById(id);
            }
        }
        catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}