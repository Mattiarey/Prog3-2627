package com.example.client.network;

import com.example.client.model.DataModel;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class MailDelete implements Runnable {
    private final DataModel dataModel;
    private final int port;

    public MailDelete(DataModel dataModel, int port) {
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
            out.println("400");
            out.println(currentUser);

            if(!in.hasNextLine())
                return;

            String response = in.nextLine();
            if(!response.equals("404")) {
            }
        } catch(Exception e) {
            dataModel.setServerStatus("SERVER DISCONNECTED");
        }
    }
}

