package com.example.client.network;

import com.example.client.model.DataModel;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class MailLogin implements Runnable {
    private final DataModel dataModel;
    private final int port;
    private final String email;

    public MailLogin(DataModel dataModel, int port, String email) {
        this.dataModel = dataModel;
        this.port = port;
        this.email = email;
    }

    @Override
    public void run() {
        if(email == null || email.isBlank())
            dataModel.setCurrentUser(null);

        try(Socket socket = new Socket("localhost", port);
            InputStream inStream = socket.getInputStream();
            OutputStream outStream = socket.getOutputStream();
            Scanner in = new Scanner(inStream);
            PrintWriter out = new PrintWriter(outStream, true))
        {
            out.println("100");
            out.println(email.trim());

            if(!in.hasNextLine())
                dataModel.setCurrentUser(null);

            String response = in.nextLine().trim();
            if(!response.equals("404"))
                dataModel.setCurrentUser(email.trim());
            else
                dataModel.setCurrentUser(null);
        } catch (Exception e) {
            System.err.println("Errore durante la verifica dell'utente: " + e.getMessage());
            dataModel.setCurrentUser(null);
        }
    }
}
