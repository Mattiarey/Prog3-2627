package com.example.client.network;

import com.example.client.model.DataModel;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SocketClient {
    private ScheduledExecutorService pollingExecutor;
    private final DataModel dataModel;
    private final int port = 9000;

    public SocketClient(DataModel dataModel) {
        this.dataModel = dataModel;
        pollingExecutor = Executors.newScheduledThreadPool(3);
    }

    public void pollingRequest() {
        pollingExecutor.scheduleAtFixedRate(new MailPolling(dataModel, port), 0, 3, TimeUnit.SECONDS);
    }

    public void sendRequest() {
        pollingExecutor.schedule(new MailSender(dataModel, port), 0, TimeUnit.SECONDS);
    }

    public void deleteRequest() {
        pollingExecutor.schedule(new MailDelete(dataModel, port), 0, TimeUnit.SECONDS);
    }

    public void loginRequest(String email) {
        pollingExecutor.schedule(new MailLogin(dataModel, port, email), 0, TimeUnit.SECONDS);
    }
}
