package org.example.config.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.config.MainApplication;
import org.example.config.domain.User;
import org.mindrot.jbcrypt.BCrypt;
import java.util.Optional;


public class LoginGUI extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("DuckChat - Login");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);

        // Câmpuri Login
        TextField userField = new TextField();
        userField.setPromptText("Username");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-base: #337ab7;");

        // Butonul de Sign Up
        Button signUpBtn = new Button("Sign In");
        signUpBtn.setStyle("-fx-base: #5cb85c; -fx-text-fill: white;");

        Label errorLabel = new Label();

        // Logică Login
        loginBtn.setOnAction(e -> {
            Optional<User> userOpt = MainApplication.applicationService.findUserByUsername(userField.getText());
            if (userOpt.isPresent() && BCrypt.checkpw(passField.getText(), userOpt.get().getPassword())) {
                User loggedUser = userOpt.get();
                ChatGUI chatWindow = new ChatGUI(loggedUser);
                ProfilePage profilePage = new ProfilePage(loggedUser);
                profilePage.show();
                //chatWindow.start(new Stage());
                primaryStage.close();
            } else {
                errorLabel.setText("Invalid credentials!");
                errorLabel.setStyle("-fx-text-fill: red;");

                userField.clear();
                passField.clear();

                // Pune cursorul înapoi pe primul câmp
                userField.requestFocus();
            }
        });

        // LOGICA DE NAVIGARE: Închide Login, Deschide Sign Up
        signUpBtn.setOnAction(e -> {
            SignUpGUI signUpWindow = new SignUpGUI();
            signUpWindow.start(new Stage()); // Deschide fereastra nouă
            primaryStage.close();           // Închide fereastra actuală
        });

        layout.getChildren().addAll(new Label("Login"), userField, passField, loginBtn, signUpBtn, errorLabel);

        primaryStage.setScene(new Scene(layout, 350, 400));
        primaryStage.show();
    }
}