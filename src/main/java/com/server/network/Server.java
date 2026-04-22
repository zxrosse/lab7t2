package com.server.network;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static final AtomicInteger clientCount = new AtomicInteger(0);
    private static volatile long lastClientConnectedTime = System.currentTimeMillis();

    public static void main(String[] args) {
        startServer();
    }

    private static void startServer() {
        ResourceBundle bundle = ResourceBundle.getBundle("server");

        int port = Integer.parseInt(bundle.getString("SERVER_PORT"));
        long monitoringInterval = Long.parseLong(bundle.getString("MONITORING_INTERVAL"));
        long shutdownTimeSeconds = Long.parseLong(bundle.getString("SHUTDOWN_TIME_SECONDS"));

        System.out.println("Сервер запускается на порте " + port + "...");

        startMonitoring(monitoringInterval, shutdownTimeSeconds);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запущен!");

            while (true) {
                Socket client = serverSocket.accept();

                clientCount.incrementAndGet();
                lastClientConnectedTime = System.currentTimeMillis();

                System.out.println("Клиент подключен: "
                        + client.getInetAddress()
                        + " | Всего клиентов: "
                        + clientCount.get());

                new Thread(new ClientThread(client)).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void startMonitoring(long interval, long shutdownTimeSeconds) {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(interval);

                    long currentTime = System.currentTimeMillis();
                    long idleTimeSeconds =
                            (currentTime - lastClientConnectedTime) / 1000;

                    System.out.println("Мониторинг: клиентов = "
                            + clientCount.get());

                    if (clientCount.get() == 0
                            && idleTimeSeconds >= shutdownTimeSeconds) {

                        System.out.println("Нет подключенных клиентов. Сервер завершает работу.");
                        System.exit(0);
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }).start();
    }

    public static void decrementClientCount() {
        int count = clientCount.decrementAndGet();
        System.out.println("Клиент отключился. Текущее количество: " + count);
    }
}