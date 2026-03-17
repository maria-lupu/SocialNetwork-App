package org.example.config.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.config.MainApplication;
import org.example.config.domain.FriendRequest;
import org.example.config.domain.User;

import java.util.List;

public class ProfilePage {
    private Stage stage;
    private User currentUser;
    private BorderPane mainLayout;
    private StackPane contentArea;
    private Button notificationsBtn;

    public ProfilePage(User user) {
        this.currentUser = user;
        this.stage = new Stage();
        this.mainLayout = new BorderPane();
        this.contentArea = new StackPane();
        setupUI();
    }

    private void setupUI() {
        mainLayout.setStyle("-fx-background-color: #FDF5E6;");

        // 1. HEADER
        mainLayout.setTop(createHeader(currentUser));

        // 2. CENTER
        contentArea.setPadding(new Insets(20));
        mainLayout.setCenter(contentArea);
        showHomeProfile();

        // 3. BOTTOM
        mainLayout.setBottom(createNavBar());
        refreshNotificationCount();

        Scene scene = new Scene(mainLayout, 900, 700);
        stage.setScene(scene);
        stage.setTitle("Profile - " + currentUser.getUsername());
    }

    private HBox createHeader(User userToShow) {
        HBox header = new HBox(25);
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-border-color: #7B1FA2; -fx-border-width: 0 0 2 0;");

        Circle avatar = new Circle(45, Color.web("#7B1FA2"));
        VBox info = new VBox(8);
        Label name = new Label(userToShow.getUsername().toUpperCase());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        name.setStyle("-fx-text-fill: #4A148C;");

        Label email = new Label(userToShow.getEmail());
        email.setStyle("-fx-font-style: italic; -fx-text-fill: #7B1FA2;");

        List<User> friends = MainApplication.applicationService.getFriendsForUser(userToShow.getId());
        Label friendsCount = new Label(friends.size() + " FRIENDS");
        friendsCount.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        info.getChildren().addAll(name, email, friendsCount);
        header.getChildren().addAll(avatar, info);
        return header;
    }

    private HBox createNavBar() {
        HBox nav = new HBox(15);
        nav.setPadding(new Insets(15));
        nav.setAlignment(Pos.CENTER);
        nav.setStyle("-fx-background-color: #E1BEE7; -fx-border-color: #7B1FA2; -fx-border-width: 2 0 0 0;");

        Button btnFriends = createNavBtn("👥 FRIENDS", "#7B1FA2");
        Button btnMsgs = createNavBtn("💬 MESSAGES", "#7B1FA2");

        // 1. ADD FRIEND
        Button addFriendBtn = createNavBtn("➕ ADD FRIEND", "#7B1FA2");

        // NOTIFICATIONS
        notificationsBtn = createNavBtn("🔔 NOTIFICATIONS (0)", "#BA68C8");

        // 1. LOGOUT
        Button btnLogout = createNavBtn("LOGOUT", "#BA68C8");

        // Acțiuni
        btnFriends.setOnAction(e -> showFriendsList());
        btnMsgs.setOnAction(e -> openMessages());
        addFriendBtn.setOnAction(e -> openAddFriendDialog());
        notificationsBtn.setOnAction(e -> openNotificationsDialog());
        btnLogout.setOnAction(e -> stage.close());

        nav.getChildren().addAll(btnFriends, btnMsgs, notificationsBtn, addFriendBtn, btnLogout);
        return nav;
    }

    private Button createNavBtn(String text, String color) {
        Button b = new Button(text);
        b.setPrefHeight(40);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10;");
        b.setMinWidth(130);
        return b;
    }

    // 2. LISTĂ PRIETENI
    private void showFriendsList() {
        VBox layout = new VBox(15);
        Label title = new Label("MY FRIENDS");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A148C; -fx-font-size: 18;");

        ListView<User> friendsView = new ListView<>();
        // Stil pentru a face ListView-ul transparent
        friendsView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent; -fx-background-insets: 0;");

        List<User> friends = MainApplication.applicationService.getFriendsForUser(currentUser.getId());
        friendsView.setItems(FXCollections.observableArrayList(friends));

        friendsView.setCellFactory(lv -> new ListCell<User>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setPadding(new Insets(10));
                    row.setStyle("-fx-background-color: #F3E5F5; -fx-background-radius: 10; -fx-border-color: #7B1FA2; -fx-border-radius: 10;");

                    Label name = new Label(item.getUsername());
                    name.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A148C;");

                    Button viewBtn = new Button("View Profile");
                    viewBtn.setStyle("-fx-background-color: #7B1FA2; -fx-text-fill: white; -fx-font-size: 11;");

                    // 3. VIEW PROFILE ACTION
                    viewBtn.setOnAction(e -> showOtherUserProfile(item));

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    row.getChildren().addAll(name, spacer, viewBtn);
                    setGraphic(row);
                    setStyle("-fx-background-color: transparent; -fx-padding: 5;");
                }
            }
        });

        layout.getChildren().addAll(title, friendsView);
        contentArea.getChildren().setAll(layout);
    }

    // 3. IMPLEMENTARE VIEW PROFILE
    private void showOtherUserProfile(User user) {
        VBox profileBox = new VBox(20);
        profileBox.setAlignment(Pos.TOP_CENTER);
        profileBox.setPadding(new Insets(20));
        profileBox.setStyle("-fx-background-color: #F3E5F5; -fx-background-radius: 20;");

        Circle largeAvatar = new Circle(60, Color.web("#7B1FA2"));
        Label name = new Label(user.getUsername());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));

        Label email = new Label(user.getEmail());

        Button backBtn = new Button("Back to My Profile");
        backBtn.setOnAction(e -> showHomeProfile());
        backBtn.setStyle("-fx-background-color: #BA68C8; -fx-text-fill: white;");

        profileBox.getChildren().addAll(largeAvatar, name, email, backBtn);
        contentArea.getChildren().setAll(profileBox);
    }

    // 4. DESCHIDERE CHAT SIMPLIFICAT
    private void openMessages() {
        ChatGUI simplifiedChat = new ChatGUI(currentUser);
        contentArea.getChildren().setAll(simplifiedChat.getSimplifiedChatView());
    }

    private void showHomeProfile() {
        contentArea.getChildren().setAll(new Label("Welcome back to your profile!"));
    }

    private void refreshNotificationCount() {
        int count = MainApplication.applicationService.getPendingRequestsCount(currentUser.getId());
        if (count > 0) {
            notificationsBtn.setText("🔔 NOTIFICATIONS (" + count + ")");
            notificationsBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            notificationsBtn.setText("🔔 NOTIFICATIONS");
            notificationsBtn.setStyle("-fx-background-color: #BA68C8; -fx-text-fill: white; -fx-font-weight: bold;");
        }
    }

    private void openNotificationsDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Friend Requests");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.setStyle("-fx-background-color: #E1BEE7;"); // Culoarea ta din ChatGUI

        List<FriendRequest> requests = MainApplication.applicationService.getPendingRequests(currentUser.getId());

        if (requests.isEmpty()) {
            layout.getChildren().add(new Label("No new notifications."));
        } else {
            for (FriendRequest req : requests) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                Label nameLabel = new Label(req.getSenderName() + " wants to be friends.");

                Button acceptBtn = new Button("Accept");
                acceptBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                acceptBtn.setOnAction(e -> {
                    MainApplication.applicationService.respondToRequest(req.getId(), "approved");
                    dialog.close();
                    refreshNotificationCount();
                    // Putem da refresh si la lista de prieteni daca e deschisa
                });

                Button rejectBtn = new Button("Reject");
                rejectBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
                rejectBtn.setOnAction(e -> {
                    MainApplication.applicationService.respondToRequest(req.getId(), "rejected");
                    dialog.close();
                    refreshNotificationCount();
                });

                row.getChildren().addAll(nameLabel, acceptBtn, rejectBtn);
                layout.getChildren().add(row);
            }
        }
        dialog.setScene(new Scene(layout, 400, 300));
        dialog.show();
    }

    private void openAddFriendDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Friend");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #FDF5E6;");

        List<User> potentialFriends = MainApplication.applicationService.getNonFriends(currentUser.getId());
        ListView<User> userListView = new ListView<>(FXCollections.observableArrayList(potentialFriends));
        userListView.setPrefHeight(200);

        userListView.setCellFactory(lv -> new ListCell<User>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getUsername());
            }
        });

        Button sendBtn = new Button("Send Request");
        sendBtn.setStyle("-fx-background-color: #7B1FA2; -fx-text-fill: white;");
        sendBtn.setMaxWidth(Double.MAX_VALUE);
        sendBtn.disableProperty().bind(userListView.getSelectionModel().selectedItemProperty().isNull());

        sendBtn.setOnAction(e -> {
            User selected = userListView.getSelectionModel().getSelectedItem();
            if(selected != null) {
                boolean success = MainApplication.applicationService.sendFriendRequest(currentUser.getId(), selected.getUsername());
                if(success) {
                    dialog.close();
                    refreshNotificationCount(); // In caz ca se schimba ceva
                }
            }
        });

        layout.getChildren().addAll(new Label("Select a user to invite:"), userListView, sendBtn);
        dialog.setScene(new Scene(layout, 300, 350));
        dialog.show();
    }
    public void show() { stage.show(); }
}