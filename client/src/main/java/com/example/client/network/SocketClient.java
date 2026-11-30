package com.example.client.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

public class SocketClient {
    private Socket requestSocket;
    private Socket pollingSocket;

    private final int port;

    public SocketClient(int port) {
        this.port = port;
    }

    public void startSocket() {
        try { //Da mettere a posto
            requestSocket = new Socket(InetAddress.getLocalHost().getHostName(), port);
            RequestSender requestSender = new RequestSender(requestSocket);
            Thread requestThread = new Thread(requestSender);
            requestThread.start();
            pollingSocket = new Socket(InetAddress.getLocalHost().getHostName(), port);
            PollingSender pollingSender = new PollingSender(pollingSocket);
            Thread pollingThread = new Thread(pollingSender);
            pollingThread.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
