package org.example.config.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.config.MainApplication;
import org.example.config.domain.Person;
import org.example.config.domain.SwimmingDuck;
import org.example.config.domain.DuckType;

public class SignUpGUI extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Create Account");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Register");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        ComboBox<String> accountTypeCombo = new ComboBox<>();
        accountTypeCombo.getItems().addAll("Person", "Duck");
        accountTypeCombo.setValue("Person");
        accountTypeCombo.setMaxWidth(Double.MAX_VALUE);

        Button registerButton = new Button("Register");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle("-fx-background-color: #5cb85c; -fx-text-fill: white;");

        Button backButton = new Button("Back to Login");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #337ab7;");

        registerButton.setOnAction(e -> {
            String user = usernameField.getText();
            String pass = passwordField.getText();
            String email = emailField.getText();

            try {
                if (accountTypeCombo.getValue().equals("Person")) {
                    Person p = new Person(user, pass, email, "", "", "", "", 0);
                    MainApplication.applicationService.addUser(p);
                } else {
                    SwimmingDuck d = new SwimmingDuck(user, pass, email, DuckType.SWIMMING, 0.0, 0.0);
                    MainApplication.applicationService.addUser(d);
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Account created successfully!");
                alert.showAndWait();

                new LoginGUI().start(new Stage());
                stage.close();

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Registration failed: " + ex.getMessage()).show();
            }
        });

        backButton.setOnAction(e -> {
            new LoginGUI().start(new Stage());
            stage.close();
        });

        layout.getChildren().addAll(titleLabel, usernameField, emailField, passwordField,
                new Label("Account Type:"), accountTypeCombo,
                registerButton, backButton);

        stage.setScene(new Scene(layout, 350, 480));
        stage.show();
    }
}