package com.example.client.network;

import java.net.Socket;

public class PollingSender implements Runnable {
    private final String polling_code;
    private final Socket pollingSocket;

    public PollingSender(Socket pollingSocket) {
        this.pollingSocket = pollingSocket;
        this.polling_code = "80";
    }

    @Override
    public void run() {

    }
}
