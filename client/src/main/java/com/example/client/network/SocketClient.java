package com.example.client.network;

import com.example.client.model.DataModel;
import com.example.client.model.Email;

import java.util.ArrayList;
import java.util.concurrent.*;

public class SocketClient {
    private ScheduledExecutorService pollingExecutor;
    private final DataModel dataModel;
    private final int port;

    public SocketClient(DataModel dataModel, int port) {
        this.dataModel = dataModel;
        this.port = port;
    }

    public void setupExecutor() {
        pollingExecutor = Executors.newScheduledThreadPool(2);
    }

    public void pollingRequest() {
        pollingExecutor.scheduleAtFixedRate(new MailPolling(dataModel, port), 0, 4, TimeUnit.SECONDS);
    }

    public void mailReadRequest(String id) {
        pollingExecutor.submit(new MailRead(dataModel, port, id));
    }

    public void sendRequest(Email sendingEmail) {
        pollingExecutor.submit(new MailSend(dataModel, port, sendingEmail));
    }

    public void deleteRequest(String deleteId) {
        pollingExecutor.submit(new MailDelete(dataModel, port, deleteId));
    }

    public boolean loginRequest(String email) throws ExecutionException, InterruptedException {
        return pollingExecutor.submit(new MailLogin(email, port)).get();
    }

    public void logoutRequest() {
        pollingExecutor.submit(new MailLogout(dataModel, port));
        shutdown();
    }

    public void shutdown() {
        if(pollingExecutor != null && !pollingExecutor.isShutdown())
            pollingExecutor.shutdown();
        dataModel.setLastIdReceived("0");
    }
}
