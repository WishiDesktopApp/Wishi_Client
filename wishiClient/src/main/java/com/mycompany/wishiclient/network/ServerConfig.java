package com.mycompany.wishiclient.network;

/**
 * Holds the server host and port used by the client when connecting to wishiServer.
 */
public final class ServerConfig {

    private static String serverIp = "127.0.0.1";
    private static int serverPort = 5005;

    private ServerConfig() {
    }

    public static String getServerIp() {
        return serverIp;
    }

    public static int getServerPort() {
        return serverPort;
    }

    public static String getEndpoint() {
        return serverIp + ":" + serverPort;
    }

    public static void setServer(String ip, int port) {
        if (ip == null || ip.isBlank()) {
            throw new IllegalArgumentException("Server IP cannot be empty.");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535.");
        }
        serverIp = ip.trim();
        serverPort = port;
    }
}
