package org.cm.controller;

import org.cm.model.*;
import org.cm.service.ConnectionManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/connection")
public class ConnectionManagerController {
    @Autowired
    private ConnectionManagerService service;

    @PostMapping("/connect")
    public ConnectResponse connect(@RequestBody ConnectRequest request) {
        return service.connect(request);
    }

    @PostMapping("/disconnect")
    public DisconnectResponse disconnect() {
        return service.disconnect();
    }

    @GetMapping("/isConnected")
    public IsConnectedResponse isConnected() {
        return service.isConnected();
    }

    @GetMapping("/currentServer")
    public CurrentServerResponse getCurrentServer() {
        return service.getCurrentServer();
    }

    @PostMapping("/addListener")
    public AddListenerResponse addConnectionListener(@RequestBody AddListenerRequest request) {
        return service.addConnectionListener(request);
    }

    @GetMapping("/stats")
    public ConnectionStatsResponse getConnectionStats() {
        return service.getConnectionStats();
    }

    @PostMapping("/autoReconnect")
    public AutoReconnectResponse setAutoReconnect(@RequestBody AutoReconnectRequest request) {
        return service.setAutoReconnect(request);
    }

    @GetMapping("/servers")
    public ServerListResponse getServerList() {
        return service.getServerList();
    }

    @PostMapping("/forceReconnect")
    public ForceReconnectResponse forceReconnect(@RequestBody ForceReconnectRequest request) {
        return service.forceReconnect(request);
    }
}

