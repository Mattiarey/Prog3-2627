package com.example.server.network;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final String[]communication_codes = new String[]{"100", "200", "300", "400"};

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            InputStream inStream = socket.getInputStream();
            OutputStream outStream = socket.getOutputStream();

            Scanner in = new Scanner(inStream);
            PrintWriter out = new PrintWriter(outStream, true);

            while(in.nextLine() != null) {
                String messageLine = in.nextLine();
                checkCode(messageLine);
            }
        }
        catch(Exception e) {

        }
        finally {
        }
    }

    private boolean checkCode(String message) {
        for(int i = 0; i < communication_codes.length; i++) {
            if(communication_codes[i].equals(message))
                return true;
        }
        return false;
    }
}
