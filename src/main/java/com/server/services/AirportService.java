package com.server.services;

import com.server.dto.AircraftDTO;
import com.server.exceptions.ResponseException;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

public class AirportService {

    private static final AirportService INSTANCE = new AirportService();
    public static AirportService getInstance() { return INSTANCE; }

    private final Map<String, AircraftDTO> fleet = new ConcurrentHashMap<>();
    private final Map<String, String> rentRegistry = new ConcurrentHashMap<>();
    private final Map<String, String> maintenanceLog = new ConcurrentHashMap<>();
    private final Deque<String> log = new ConcurrentLinkedDeque<>();

    private AirportService() {}

    private void addLog(String action) {
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        log.addFirst(ts + ": " + action);
    }

    public AircraftDTO create(AircraftDTO dto) {
        validate(dto);
        String key = dto.getModel().trim();
        if (fleet.containsKey(key)) throw new ResponseException("Модель уже существует: " + key);

        fleet.put(key, dto);
        addLog("Добавлен аппарат " + key);
        return dto;
    }

    public List<AircraftDTO> getAll() {
        return fleet.values().stream()
                .sorted(Comparator.comparing(AircraftDTO::getModel))
                .collect(Collectors.toList());
    }

    public AircraftDTO getByModel(String model) {
        if (model == null || model.trim().isEmpty()) throw new ResponseException("model пустой");
        AircraftDTO dto = fleet.get(model.trim());
        if (dto == null) throw new ResponseException("Не найдено: " + model);
        return dto;
    }

    public AircraftDTO update(AircraftDTO dto) {
        validate(dto);
        String key = dto.getModel().trim();
        if (!fleet.containsKey(key)) throw new ResponseException("Нельзя обновить. Не найдено: " + key);

        fleet.put(key, dto);
        addLog("Обновлен аппарат " + key);
        return dto;
    }

    public AircraftDTO delete(String model) {
        if (model == null || model.trim().isEmpty()) throw new ResponseException("model пустой");
        String key = model.trim();

        AircraftDTO removed = fleet.remove(key);
        if (removed == null) throw new ResponseException("Нельзя удалить. Не найдено: " + key);

        rentRegistry.remove(key);
        maintenanceLog.remove(key);

        addLog("Удален объект: " + key);
        return removed;
    }

    public String rent(String model, String customer) {
        AircraftDTO dto = getByModel(model);
        if (customer == null || customer.trim().isEmpty()) throw new ResponseException("Имя клиента пустое");

        rentRegistry.put(dto.getModel(), customer.trim());
        addLog("Аренда: " + dto.getModel() + " -> " + customer.trim());
        return dto.getModel() + " успешно арендован клиентом: " + customer.trim();
    }

    public String maintenance(String model) {
        AircraftDTO dto = getByModel(model);
        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        maintenanceLog.put(dto.getModel(), "Пройдено ТО: " + date);
        addLog("Техосмотр проведен: " + dto.getModel());

        return "Технический осмотр аппарата " + dto.getModel() + " завершен (" + date + ").";
    }

    public String stats() {
        if (fleet.isEmpty()) return "Нет данных для статистики.";

        Map<String, Long> countByType = fleet.values().stream()
                .collect(Collectors.groupingBy(a -> a.getType().name(), Collectors.counting()));

        DoubleSummaryStatistics rangeStats = fleet.values().stream()
                .collect(Collectors.summarizingDouble(AircraftDTO::getRange));

        List<AircraftDTO> top3 = fleet.values().stream()
                .sorted(Comparator.comparingDouble(AircraftDTO::getCapacity).reversed())
                .limit(3)
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("Количество по типам: ").append(countByType).append("\n");
        sb.append("Средняя дальность по парку: ").append(String.format(Locale.US, "%.2f", rangeStats.getAverage())).append("\n");
        sb.append("Топ-3 самых грузоподъемных:\n");
        for (int i = 0; i < top3.size(); i++) {
            AircraftDTO a = top3.get(i);
            sb.append(i + 1).append(") ")
                    .append(a.getModel()).append(" [").append(a.getType()).append("]")
                    .append(", capacity=").append(a.getCapacity())
                    .append(", year=").append(a.getYear())
                    .append(", price=").append(a.getPrice())
                    .append("\n");
        }
        return sb.toString();
    }

    public String getLog() {
        StringBuilder sb = new StringBuilder();

        sb.append("Журнал операций:\n");
        for (String s : log) sb.append(s).append("\n");

        sb.append("\nЖурнал ТО:\n");
        for (Map.Entry<String, String> e : maintenanceLog.entrySet()) {
            sb.append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
        }

        sb.append("\nРеестр аренды:\n");
        for (Map.Entry<String, String> e : rentRegistry.entrySet()) {
            sb.append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
        }

        return sb.toString();
    }

    private void validate(AircraftDTO dto) {
        if (dto == null) throw new ResponseException("Пустой объект");
        if (dto.getType() == null) throw new ResponseException("type обязателен");
        if (dto.getModel() == null || dto.getModel().trim().isEmpty()) throw new ResponseException("model обязателен");
        if (dto.getYear() <= 0) throw new ResponseException("year некорректен");
    }
}