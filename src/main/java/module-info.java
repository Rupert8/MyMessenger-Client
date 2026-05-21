module ua.rupert.messenger {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires java.logging;
    requires org.slf4j;
    requires tools.jackson.databind;
    requires java.net.http;
    requires jdk.httpserver;
    requires spring.messaging;
    requires spring.websocket;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.fasterxml.jackson.databind;
    requires tyrus.standalone.client;
    requires javafx.base;
    requires javafx.graphics;
    requires java.desktop;
    //requires ua.rupert.messenger;

    opens ua.rupert.messenger.dto to tools.jackson.databind;
    opens ua.rupert.messenger.security.jwt to tools.jackson.databind;

    opens ua.rupert.messenger to javafx.fxml;
    opens ua.rupert.messenger.controller to javafx.fxml;
    opens ua.rupert.messenger.utils.window to javafx.fxml;
    opens ua.rupert.messenger.service to javafx.fxml;

    exports ua.rupert.messenger;
    exports ua.rupert.messenger.controller;
    exports ua.rupert.messenger.utils.window;
    exports ua.rupert.messenger.service;
    exports ua.rupert.messenger.utils.config.storage;
    exports ua.rupert.messenger.dto;

    opens ua.rupert.messenger.utils.config.storage to javafx.fxml;
    exports ua.rupert.messenger.websocket;

    opens ua.rupert.messenger.websocket to javafx.fxml;
    exports ua.rupert.messenger.concurrent;
    opens ua.rupert.messenger.concurrent to javafx.fxml;

}