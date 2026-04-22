package com.client.network;

import com.client.exceptions.NoConnectionException;
import com.common.network.Request;
import com.common.network.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ResourceBundle;

public class Client {
    private static Client instance;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private Client() {
        connect();
    }

    public static synchronized Client getInstance() {
        if (instance == null) instance = new Client();
        return instance;
    }

    private void connect() {
        ResourceBundle bundle = ResourceBundle.getBundle("server");
        String ip = bundle.getString("SERVER_IP");
        int port = Integer.parseInt(bundle.getString("SERVER_PORT"));

        try {
            socket = new Socket(ip, port);

            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            System.out.println("Connected to server " + ip + ":" + port);
        } catch (Exception e) {
            throw new NoConnectionException("Failed to connect to " + ip + ":" + port);
        }
    }

    public Response sendRequest(Request request) {
        try {
            out.writeObject(request);
            out.flush();
            return (Response) in.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Connection error", null);
        }
    }

    public void close() {
        try { if (in != null) in.close(); } catch (Exception ignored) {}
        try { if (out != null) out.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        instance = null;
        System.out.println("Disconnected.");
    }
}