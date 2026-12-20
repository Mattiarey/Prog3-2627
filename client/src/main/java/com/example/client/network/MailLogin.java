package com.example.client.network;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.Callable;

public class MailLogin implements Callable<Boolean> {
    private static final String LOGIN_CODE = "100";

    private final int port;
    private final String email;
    private final JSONParser parser;

    public MailLogin(String email, int port) {
        this.email = email;
        this.port = port;
        parser = new JSONParser();
    }

    @SuppressWarnings("unchecked")
    @Override
    public Boolean call() throws RuntimeException {
        if(email == null || email.isBlank())
            return false;

        try(Socket socket = new Socket("localhost", port);
             InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            JSONObject req = new JSONObject();
            req.put("op", LOGIN_CODE);
            req.put("mail", email.trim());
            out.println(req.toJSONString());

            JSONObject res = (JSONObject) parser.parse(in.nextLine());
            return LOGIN_CODE.equals(res.get("status"));
        }
        catch(ParseException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}