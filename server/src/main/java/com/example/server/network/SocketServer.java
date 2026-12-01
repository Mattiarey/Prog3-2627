package com.example.server.network;

import com.example.server.model.DataModel;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServer {
    private ServerSocket serverSocket;
    private final int port;
    private final int numThread;
    private final DataModel dataModel;

    public SocketServer(int numThread, int port, DataModel dataModel) {
        this.numThread = numThread;
        this.port = port;
        this.dataModel = dataModel;
    }

    public void startSocket() {
        ExecutorService exec = Executors.newFixedThreadPool(numThread);
        try {
            serverSocket = new ServerSocket(port);
            while(true) {
                Socket s = serverSocket.accept();
                Runnable r = new ClientHandler(s, dataModel);
                exec.execute(r);
            }
        }
        catch(Exception e) {
            System.out.println("Errore nella creazione del ServerSocket");
        }
        finally {
            try {
                serverSocket.close();
                exec.shutdown();
            }
            catch(Exception e){
                System.out.println("Errore nella chiusura del ServerSocket");
            }
        }
    }
}