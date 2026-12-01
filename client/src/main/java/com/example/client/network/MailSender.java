package com.example.client.network;

import com.example.client.model.DataModel;

public class MailSender implements Runnable {
    private final DataModel dataModel;
    private final int port;

    public MailSender(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    @Override
    public void run() {

    }
}
