package com.example.client.network;

import com.example.client.model.DataModel;

import java.util.concurrent.*;

public class SocketClient {
    private ScheduledExecutorService pollingExecutor;
    private final DataModel dataModel;
    private final int port = 9000;

    public SocketClient(DataModel dataModel) {
        this.dataModel = dataModel;
    }

    public void setupExecutor() {
        pollingExecutor = Executors.newScheduledThreadPool(2);
    }

    public void pollingRequest() {
        pollingExecutor.scheduleAtFixedRate(new MailPolling(dataModel, port), 0, 3, TimeUnit.SECONDS);
    }

    public void sendRequest() {
        pollingExecutor.submit(new MailSend(dataModel, port));
    }

    public void deleteRequest() {
        pollingExecutor.submit(new MailDelete(dataModel, port));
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
    }
}
