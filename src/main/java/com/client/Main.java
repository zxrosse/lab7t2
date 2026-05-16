package com.client;

import com.gui.utils.enums.StagePath;
import com.gui.utils.enums.Loader;
import com.client.network.Client;
import com.common.enums.Operation;
import com.common.network.Request;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Аэропорт — Система управления флотом");

        try {
            Client.getInstance();

            Loader.loadSceneWithThrowException(primaryStage, StagePath.MENU);

            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Не удалось запустить графическое приложение: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Ошибка подключения к серверу: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        try {
            Client client = Client.getInstance();
            if (client != null) {
                client.sendRequest(new Request(Operation.DISCONNECT, null));
                client.close();
            }
        } catch (Exception ignored) {
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}