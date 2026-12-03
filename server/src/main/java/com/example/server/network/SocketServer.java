package com.example.server.network;

import com.example.server.model.DataModel;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServer {
    private static volatile boolean running = false;
    private static ServerSocket serverSocket;
    private static ExecutorService exec;
    private final int numThread;
    private final int port;
    private final DataModel dataModel;

    public SocketServer(int numThread, int port, DataModel dataModel) {
        this.numThread = numThread;
        this.port = port;
        this.dataModel = dataModel;
    }

    public void startSocket() {
        exec = Executors.newFixedThreadPool(numThread);
        running = true;
        try {
            serverSocket = new ServerSocket(port);
            while(running) {
                Socket s = serverSocket.accept();
                Runnable r = new ClientHandler(s, dataModel);
                exec.execute(r);
            }
        }
        catch(IOException e) {
            if(running)
                System.out.println("Errore nella creazione o esecuzione del ServerSocket");
        }
        finally {
            shutdown();
        }
    }

    public static void shutdown() {
        running = false;
        try {
            if(serverSocket != null && !serverSocket.isClosed())
                serverSocket.close();
        }
        catch(Exception e) {
            System.out.println("Errore nella chiusura del ServerSocket");
        }
        if(exec != null && !exec.isShutdown())
            exec.shutdown();
    }
}