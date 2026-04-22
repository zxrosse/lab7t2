package com.server.network;

import com.common.enums.Operation;
import com.common.network.Request;
import com.common.network.Response;
import com.server.controllers.AirportController;
import com.server.exceptions.ResponseException;

import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientThread implements Runnable {

    private final Socket socket;
    private final AirportController controller = new AirportController();

    public ClientThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        System.out.println("Поток запущен: " + Thread.currentThread().getName());

        try (ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.flush();

            boolean running = true;

            while (running) {

                Object obj = in.readObject();

                if (!(obj instanceof Request)) {
                    out.writeObject(new Response(false, "Invalid request", null));
                    out.flush();
                    continue;
                }

                Request request = (Request) obj;

                Response response = process(request);

                out.writeObject(response);
                out.flush();

                if (request.getOperation() == Operation.DISCONNECT) {
                    running = false;
                }
            }

        } catch (EOFException e) {
            System.out.println("Клиент закрыл соединение.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
            Server.decrementClientCount();
        }
    }

    private Response process(Request request) {
        try {

            Operation op = request.getOperation();

            switch (op) {
                case CREATE_AIRCRAFT:
                    return controller.create(request);

                case GET_ALL_AIRCRAFT:
                    return controller.getAll();

                case GET_AIRCRAFT_BY_MODEL:
                    return controller.getByModel(request);

                case UPDATE_AIRCRAFT:
                    return controller.update(request);

                case DELETE_AIRCRAFT:
                    return controller.delete(request);

                case RENT_AIRCRAFT:
                    return controller.rent(request);

                case MAINTENANCE_AIRCRAFT:
                    return controller.maintenance(request);

                case GET_STATS:
                    return controller.stats();

                case GET_LOG:
                    return controller.log();

                case DISCONNECT:
                    return new Response(true, "Отключено", null);

                default:
                    return new Response(false, "Unknown operation", null);
            }

        } catch (ResponseException e) {
            return new Response(false, e.getMessage(), null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Server error", null);
        }
    }
}