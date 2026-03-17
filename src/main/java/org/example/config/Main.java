package org.example.config;

import org.example.config.repo.RepoDB;
import org.example.config.service.Service;
import org.example.config.ui.ConsoleUI;

import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        Properties props = Config.getProperties();
        String dbUrl = props.getProperty("db.url");
        String dbUsername = props.getProperty("db.username");
        String dbPassword = props.getProperty("db.password");
        RepoDB repo = new RepoDB(dbUrl, dbUsername, dbPassword);
        Service service = new Service(repo);
        ConsoleUI ui = new ConsoleUI(service);
        ui.run();
    }
}