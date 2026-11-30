package com.example.server.network;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientHandler implements Runnable {
    private final Socket socket;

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
                String mailLine = in.nextLine();
                if(checkEmails(mailLine)) {
                    String codeLine = in.nextLine();
                    executeTask(codeLine);
                }
            }
        }
        catch(Exception e) {

        }
        finally {
        }
    }

    private boolean checkEmails(String mail) {
        return true;
    }

    private String executeTask(String codeLine) {
        String response = "";
        switch(codeLine) {
            case "100":
                response = "";
                break;
            case "200":
                response = "";
                break;

            case "300":
                response = "";
                break;
            case "400":
                response = "";
                break;
                default:

        }
        return response;
    }
}
