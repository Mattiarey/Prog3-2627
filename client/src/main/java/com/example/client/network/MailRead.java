package com.example.client.network;

import com.example.client.model.DataModel;

public class MailRead implements Runnable {
    private final String id;
    private final int port;
    private final DataModel dataModel;

    public MailRead(DataModel dataModel, int port, String id) {
        this.dataModel = dataModel;
        this.port = port;
        this.id = id;
    }

    @Override
    public void run() {
        //LOGICA INVIO ID CON NUOVA REGEX
    }
}
