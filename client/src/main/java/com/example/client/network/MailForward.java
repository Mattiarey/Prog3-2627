package com.example.client.network;

import com.example.client.model.DataModel;

public class MailForward implements Runnable {
    private final DataModel dataModel;
    private final int port;

    public MailForward(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {

    }
}
