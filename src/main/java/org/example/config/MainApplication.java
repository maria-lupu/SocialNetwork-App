// src/main/java/org/example/config/Main.java
package org.example.config;

import javafx.application.Application;
import org.example.config.repo.PagingRepoDB;
import org.example.config.repo.RepoDB;
import org.example.config.service.Service;
import org.example.config.ui.GUIApplication;
import org.example.config.ui.LoginGUI;

import java.util.Properties;

public class MainApplication {
    // Variabilă statică pentru a transmite Service-ul către clasa JavaFX
    public static Service applicationService;

    public static void main(String[] args) {

        Properties props = Config.getProperties();
        String dbUrl = props.getProperty("db.url");
        String dbUsername = props.getProperty("db.username");
        String dbPassword = props.getProperty("db.password");


        //RepoDB repo = new RepoDB(dbUrl, dbUsername, dbPassword);
        PagingRepoDB pagingRepo = new PagingRepoDB(dbUrl, dbUsername, dbPassword);

        applicationService = new Service(pagingRepo);

        // 2. Lansarea Interfeței Grafice
        Application.launch(LoginGUI.class, args);
    }
}