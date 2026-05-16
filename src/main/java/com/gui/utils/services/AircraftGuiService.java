package com.gui.utils.services;

import com.client.network.Client;
import com.common.enums.Operation;
import com.common.network.Request;
import com.common.network.Response;
import com.common.utils.JsonUtil;
import com.google.gson.JsonObject;
import com.server.dto.AircraftDTO;

public class AircraftGuiService {
    private final Client networkClient = Client.getInstance();

    public Response getAll() {
        return networkClient.sendRequest(new Request(Operation.GET_ALL_AIRCRAFT, null));
    }

    public Response create(AircraftDTO dto) {
        String json = JsonUtil.GSON.toJson(dto);
        return networkClient.sendRequest(new Request(Operation.CREATE_AIRCRAFT, json));
    }

    public Response delete(String model) {
        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);
        return networkClient.sendRequest(new Request(Operation.DELETE_AIRCRAFT, obj.toString()));
    }

    public Response rent(String model, String customer) {
        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);
        obj.addProperty("customer", customer);
        return networkClient.sendRequest(new Request(Operation.RENT_AIRCRAFT, obj.toString()));
    }

    public Response maintenance(String model) {
        JsonObject obj = new JsonObject();
        obj.addProperty("model", model);
        return networkClient.sendRequest(new Request(Operation.MAINTENANCE_AIRCRAFT, obj.toString()));
    }
}