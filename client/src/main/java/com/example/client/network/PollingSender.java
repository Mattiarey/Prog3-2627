package com.example.client.network;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class PollingSender implements Runnable {
    private final String polling_code;
    private final Socket pollingSocket;

    public PollingSender(Socket pollingSocket) {
        this.pollingSocket = pollingSocket;
        this.polling_code = "80";
    }

    @Override
    public void run() {
        try {
            InputStream inStream = pollingSocket.getInputStream();
            OutputStream outStream = pollingSocket.getOutputStream();

            Scanner in = new Scanner(inStream);
            PrintWriter out = new PrintWriter(outStream, true);

            out.println("MAIL USER\n" + "100");

        }
        catch(Exception e) {

        }
        finally {
        }
    }
}
