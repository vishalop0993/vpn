package org.cm.listener;

public interface ConnectionListener {
    void onConnected(String server);
    void onDisconnected(String server, String reason);
    void onReconnecting(String server);
}

