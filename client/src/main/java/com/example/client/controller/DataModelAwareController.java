package com.example.client.controller;

import com.example.client.model.DataModel;
import com.example.client.network.SocketClient;
import com.example.client.view.ViewChanger;

public interface DataModelAwareController {
        void setup(DataModel dataModel, SocketClient socket, ViewChanger viewChanger);
}
