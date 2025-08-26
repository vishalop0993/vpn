package org.cm.service;

import org.cm.listener.ConnectionListener;
import org.cm.model.*;
import org.cm.constant.ConnectionManagerConstants;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConnectionManagerService {
    private boolean connected = false;
    private String currentServer = null;
    private boolean autoReconnect = false;
    private final List<String> serverList = Arrays.asList("vpn1.example.com", "vpn2.example.com", "vpn3.example.com");
    private final List<ConnectionListener> listeners = new ArrayList<>();
    private long connectionStartTime = 0;

    public ConnectResponse connect(ConnectRequest request) {
        String server = request.getServer();
        if (server == null || server.isEmpty()) {
            server = serverList.get(0); // Simulate server selector
        }
        // Simulate authentication, encryption, network config, monitoring
        this.connected = true;
        this.currentServer = server;
        this.connectionStartTime = System.currentTimeMillis();
        final String selectedServer = server;
        listeners.forEach(l -> l.onConnected(selectedServer));
        ConnectResponse response = new ConnectResponse();
        response.setStatus(ConnectionManagerConstants.STATUS_SUCCESS);
        response.setServer(selectedServer);
        response.setMessage(ConnectionManagerConstants.MSG_CONNECTED_SUCCESS);
        return response;
    }

    public DisconnectResponse disconnect() {
        if (!connected) {
            DisconnectResponse response = new DisconnectResponse();
            response.setStatus(ConnectionManagerConstants.STATUS_FAILURE);
            response.setMessage("No active connection");
            return response;
        }
        listeners.forEach(l -> l.onDisconnected(currentServer, "User requested disconnect"));
        this.connected = false;
        this.currentServer = null;
        this.connectionStartTime = 0;
        DisconnectResponse response = new DisconnectResponse();
        response.setStatus(ConnectionManagerConstants.STATUS_SUCCESS);
        response.setMessage(ConnectionManagerConstants.MSG_DISCONNECTED_SUCCESS);
        return response;
    }

    public IsConnectedResponse isConnected() {
        IsConnectedResponse response = new IsConnectedResponse();
        response.setConnected(connected);
        response.setServer(connected ? currentServer : null);
        return response;
    }

    public CurrentServerResponse getCurrentServer() {
        CurrentServerResponse response = new CurrentServerResponse();
        response.setServer(currentServer);
        response.setStatus(connected ? ConnectionManagerConstants.STATUS_CONNECTED : ConnectionManagerConstants.STATUS_DISCONNECTED);
        return response;
    }

    public AddListenerResponse addConnectionListener(AddListenerRequest request) {
        // Simulate listener registration
        listeners.add(new ConnectionListener() {
            @Override
            public void onConnected(String server) {}
            @Override
            public void onDisconnected(String server, String reason) {}
            @Override
            public void onReconnecting(String server) {}
        });
        AddListenerResponse response = new AddListenerResponse();
        response.setStatus(ConnectionManagerConstants.STATUS_SUCCESS);
        response.setMessage(ConnectionManagerConstants.MSG_LISTENER_ADDED);
        return response;
    }

    public ConnectionStatsResponse getConnectionStats() {
        ConnectionStatsResponse response = new ConnectionStatsResponse();
        response.setServer(currentServer);
        response.setStatus(connected ? ConnectionManagerConstants.STATUS_CONNECTED : ConnectionManagerConstants.STATUS_DISCONNECTED);
        response.setUptime(connected ? getUptime() : "00:00:00");
        response.setLatency(connected ? 50 : 0);
        response.setPacketLoss(connected ? 0.2 : 0.0);
        ConnectionStatsResponse.Bandwidth bandwidth = new ConnectionStatsResponse.Bandwidth();
        bandwidth.setUpload(connected ? "1.2 Mbps" : "0 Mbps");
        bandwidth.setDownload(connected ? "5.8 Mbps" : "0 Mbps");
        response.setBandwidth(bandwidth);
        return response;
    }

    public AutoReconnectResponse setAutoReconnect(AutoReconnectRequest request) {
        this.autoReconnect = request.isEnable();
        AutoReconnectResponse response = new AutoReconnectResponse();
        response.setStatus(ConnectionManagerConstants.STATUS_SUCCESS);
        response.setMessage(autoReconnect ? ConnectionManagerConstants.MSG_AUTO_RECONNECT_ENABLED : ConnectionManagerConstants.MSG_AUTO_RECONNECT_DISABLED);
        return response;
    }

    public ServerListResponse getServerList() {
        ServerListResponse response = new ServerListResponse();
        response.setServers(serverList);
        return response;
    }

    public ForceReconnectResponse forceReconnect(ForceReconnectRequest request) {
        String server = request.getServer();
        if (!connected) {
            ConnectRequest connectRequest = new ConnectRequest();
            connectRequest.setServer(server);
            connect(connectRequest);
        } else {
            disconnect();
            ConnectRequest connectRequest = new ConnectRequest();
            connectRequest.setServer(server);
            connect(connectRequest);
        }
        listeners.forEach(l -> l.onReconnecting(server));
        ForceReconnectResponse response = new ForceReconnectResponse();
        response.setStatus(ConnectionManagerConstants.STATUS_SUCCESS);
        response.setMessage(String.format(ConnectionManagerConstants.MSG_RECONNECTING, server));
        return response;
    }

    private String getUptime() {
        if (connectionStartTime == 0) return "00:00:00";
        long uptimeMillis = System.currentTimeMillis() - connectionStartTime;
        long seconds = uptimeMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
    }
}
