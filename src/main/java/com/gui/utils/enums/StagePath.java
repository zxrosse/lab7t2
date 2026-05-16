package com.gui.utils.enums;

import lombok.Getter;

@Getter
public enum StagePath {
    MENU("/views/menu.fxml"),
    AIRCRAFT_MANAGEMENT("/views/aircraft.fxml");

    private final String pathToFxml;

    StagePath(String pathToFxml) {
        this.pathToFxml = pathToFxml;
    }
}