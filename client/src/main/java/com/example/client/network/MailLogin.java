package com.example.client.network;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.Callable;

public class MailLogin implements Callable<Boolean> {
    private final int port;
    private final String email;

    public MailLogin(String email, int port) {
        this.email = email;
        this.port = port;
    }

    @Override
    public Boolean call() {
        if(email == null || email.isBlank())
            return false;

        try(Socket socket = new Socket("localhost", port);
             InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream);
             PrintWriter out = new PrintWriter(outStream, true)) {
            out.println("100");
            out.println(email.trim());

            if(!in.hasNextLine())
                return false;

            String response = in.nextLine().trim();
            return !response.equals("404");
        } catch(Exception e) {
            System.err.println("Errore durante la verifica dell'utente: " + e.getMessage());
            return false;
        }
    }
}
