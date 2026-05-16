package com.gui.utils.controllers;

import com.client.network.Client;
import com.common.enums.Operation;
import com.common.network.Request;
import com.gui.utils.enums.StagePath;
import com.gui.utils.enums.AlertUtil;
import com.gui.utils.enums.Loader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class MenuController {

    @FXML private Button aircraftManageButton;
    @FXML private Button exitButton;

    @FXML
    void onAircraftManage(ActionEvent event) {
        Loader.loadScene((Stage) aircraftManageButton.getScene().getWindow(), StagePath.AIRCRAFT_MANAGEMENT);
    }

    @FXML
    void onExit(ActionEvent event) {
        if (AlertUtil.confirmation("Выход", "Вы уверены, что хотите выйти?") == ButtonType.OK) {
            Client.getInstance().sendRequest(new Request(Operation.DISCONNECT, null));
            Client.getInstance().close();
            System.exit(0);
        }
    }
}