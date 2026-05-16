module com.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires com.google.gson;
    requires static lombok;

    opens com.gui.utils.controllers to javafx.fxml;
    opens com.server.dto to javafx.base, com.google.gson;
    opens com.common.network to com.google.gson;

    exports com.client;
}