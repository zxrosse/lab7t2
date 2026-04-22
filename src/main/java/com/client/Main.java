package com.client;

import com.client.network.Client;
import com.common.enums.Operation;
import com.common.network.Request;
import com.common.network.Response;
import com.common.utils.JsonUtil;
import com.google.gson.JsonObject;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Client client = Client.getInstance();
        Scanner sc = new Scanner(System.in);

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Выберите действие: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        createAircraft(sc, client);
                        break;
                    case "2":
                        getAll(client);
                        break;
                    case "3":
                        getByModel(sc, client);
                        break;
                    case "4":
                        updateAircraft(sc, client);
                        break;
                    case "5":
                        deleteAircraft(sc, client);
                        break;
                    case "6":
                        rentAircraft(sc, client);
                        break;
                    case "7":
                        maintenanceAircraft(sc, client);
                        break;
                    case "8":
                        getStats(client);
                        break;
                    case "9":
                        getLog(client);
                        break;
                    case "0": {
                        Response r = client.sendRequest(new Request(Operation.DISCONNECT, null));
                        printResponse(r);
                        client.close();
                        running = false;
                        break;
                    }
                    default:
                        System.out.println("Неверный пункт меню!");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
        }

        sc.close();
    }

    private static void createAircraft(Scanner sc, Client client) {
        String json = readAircraftJson(sc);
        Response r = client.sendRequest(new Request(Operation.CREATE_AIRCRAFT, json));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void getAll(Client client) {
        Response r = client.sendRequest(new Request(Operation.GET_ALL_AIRCRAFT, null));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void getByModel(Scanner sc, Client client) {
        System.out.print("Введите модель: ");
        String model = sc.nextLine();

        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);

        Response r = client.sendRequest(new Request(Operation.GET_AIRCRAFT_BY_MODEL, obj.toString()));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void updateAircraft(Scanner sc, Client client) {
        System.out.println("Обновление (модель должна существовать на сервере).");
        String json = readAircraftJson(sc);

        Response r = client.sendRequest(new Request(Operation.UPDATE_AIRCRAFT, json));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void deleteAircraft(Scanner sc, Client client) {
        System.out.print("Введите модель для удаления: ");
        String model = sc.nextLine();

        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);

        Response r = client.sendRequest(new Request(Operation.DELETE_AIRCRAFT, obj.toString()));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void rentAircraft(Scanner sc, Client client) {
        System.out.print("Модель: ");
        String model = sc.nextLine();
        System.out.print("Клиент: ");
        String customer = sc.nextLine();

        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);
        obj.addProperty("customer", customer);

        Response r = client.sendRequest(new Request(Operation.RENT_AIRCRAFT, obj.toString()));
        printResponse(r);
    }

    private static void maintenanceAircraft(Scanner sc, Client client) {
        System.out.print("Модель: ");
        String model = sc.nextLine();

        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);

        Response r = client.sendRequest(new Request(Operation.MAINTENANCE_AIRCRAFT, obj.toString()));
        printResponse(r);
    }

    private static void getStats(Client client) {
        Response r = client.sendRequest(new Request(Operation.GET_STATS, null));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static void getLog(Client client) {
        Response r = client.sendRequest(new Request(Operation.GET_LOG, null));
        printResponse(r);
        if (r.getData() != null) System.out.println("DATA:\n" + r.getData());
    }

    private static String readAircraftJson(Scanner sc) {
        System.out.print("Тип (PLANE/HELICOPTER/DRONE): ");
        String type = sc.nextLine().trim().toUpperCase();

        System.out.print("Модель: ");
        String model = sc.nextLine();

        System.out.print("Дальность: ");
        double range = Double.parseDouble(sc.nextLine());

        System.out.print("Грузоподъемность: ");
        double capacity = Double.parseDouble(sc.nextLine());

        System.out.print("Год выпуска: ");
        int year = Integer.parseInt(sc.nextLine());

        System.out.print("Цена: ");
        double price = Double.parseDouble(sc.nextLine());

        JsonObject obj = new JsonObject();
        obj.addProperty("type", type);
        obj.addProperty("model", model);
        obj.addProperty("range", range);
        obj.addProperty("capacity", capacity);
        obj.addProperty("year", year);
        obj.addProperty("price", price);

        return JsonUtil.GSON.toJson(obj);
    }

    private static void printResponse(Response r) {
        System.out.println("success: " + r.isSuccess());
        System.out.println("message: " + r.getMessage());
    }

    private static void printMenu() {
        System.out.println("[1] CREATE aircraft");
        System.out.println("[2] READ all aircraft");
        System.out.println("[3] READ by model");
        System.out.println("[4] UPDATE aircraft");
        System.out.println("[5] DELETE aircraft");
        System.out.println("[6] RENT aircraft");
        System.out.println("[7] MAINTENANCE aircraft");
        System.out.println("[8] STATS");
        System.out.println("[9] LOG");
        System.out.println("[0] DISCONNECT + exit");
    }
}