package com.example.client.network;

import java.net.Socket;

public class RequestSender implements Runnable {
    private final Socket clientSocket;
    private final String[]communication_codes;

    public RequestSender(Socket clientSocket) {
        this.communication_codes = new String[]{"100", "200", "300", "400"};
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {

    }
}
