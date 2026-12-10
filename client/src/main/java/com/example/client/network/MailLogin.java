package com.example.client.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;

public class MailLogin implements Callable<Boolean> {
    private static final String LOGIN_CODE = "100";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^|\\s]+$");

    private final int port;
    private final String email;

    public MailLogin(String email, int port) {
        this.email = email;
        this.port = port;
    }

    @Override
    public Boolean call() throws IOException {
        if(email == null || email.isBlank())
            return false;

        String cleanEmail = email.trim();
        if(!EMAIL_PATTERN.matcher(cleanEmail).matches())
            return false;

        try(Socket socket = new Socket("localhost", port);
             InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            out.println(LOGIN_CODE + "|" + cleanEmail);

            if(!in.hasNextLine())
                return false;

            String response = in.nextLine().trim();
            return LOGIN_CODE.equals(response);
        }
    }
}