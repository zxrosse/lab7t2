package com.server.controllers;

import com.common.network.Request;
import com.common.network.Response;
import com.common.utils.JsonUtil;
import com.server.dto.AircraftDTO;
import com.server.dto.ModelRequest;
import com.server.dto.RentRequest;
import com.server.services.AirportService;

public class AirportController {

    private final AirportService service = AirportService.getInstance();

    public Response create(Request request) {
        AircraftDTO dto = JsonUtil.GSON.fromJson(request.getData(), AircraftDTO.class);
        AircraftDTO created = service.create(dto);
        return new Response(true, "Создано", JsonUtil.GSON.toJson(created));
    }

    public Response getAll() {
        return new Response(true, "OK", JsonUtil.GSON.toJson(service.getAll()));
    }

    public Response getByModel(Request request) {
        ModelRequest mr = JsonUtil.GSON.fromJson(request.getData(), ModelRequest.class);
        AircraftDTO found = service.getByModel(mr.getModel());
        return new Response(true, "OK", JsonUtil.GSON.toJson(found));
    }

    public Response update(Request request) {
        AircraftDTO dto = JsonUtil.GSON.fromJson(request.getData(), AircraftDTO.class);
        AircraftDTO updated = service.update(dto);
        return new Response(true, "Обновлено", JsonUtil.GSON.toJson(updated));
    }

    public Response delete(Request request) {
        ModelRequest mr = JsonUtil.GSON.fromJson(request.getData(), ModelRequest.class);
        AircraftDTO removed = service.delete(mr.getModel());
        return new Response(true, "Удалено", JsonUtil.GSON.toJson(removed));
    }

    public Response rent(Request request) {
        RentRequest rr = JsonUtil.GSON.fromJson(request.getData(), RentRequest.class);
        String msg = service.rent(rr.getModel(), rr.getCustomer());
        return new Response(true, msg, null);
    }

    public Response maintenance(Request request) {
        ModelRequest mr = JsonUtil.GSON.fromJson(request.getData(), ModelRequest.class);
        String msg = service.maintenance(mr.getModel());
        return new Response(true, msg, null);
    }

    public Response stats() {
        return new Response(true, "OK", service.stats());
    }

    public Response log() {
        return new Response(true, "OK", service.getLog());
    }
}