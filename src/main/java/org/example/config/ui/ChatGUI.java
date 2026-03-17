package org.example.config.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.config.MainApplication;
import org.example.config.domain.FriendRequest;
import org.example.config.domain.Message;
import org.example.config.domain.User;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class ChatGUI  {

    // --- DATE ---
    private User currentUser;
    private User selectedContact = null;
    private Message selectedMessageForReply = null;

    // --- COMPONENTE UI ---
    private VBox chatMessagesBox;
    private ScrollPane scrollPane;
    private TextField messageField;
    private ListView<User> userListView;
    private HBox replyPreviewBar;
    private Label replyContentLabel;
    private Button notificationsBtn = new Button("🔔 NOTIFICATIONS (0)");

    public ChatGUI(User currentUser) {
        this.currentUser = currentUser;
    }

    public void start(Stage primaryStage) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FDF5E6;"); // Fundalul tau original

        // 1. Sidebar (Contacts + Logout)
        mainLayout.setLeft(createSidebar(primaryStage));

        // 2. Chat Area (Messages)
        mainLayout.setCenter(createChatArea());

        // 3. Bottom Area (Reply Bar + Input)
        mainLayout.setBottom(createBottomArea());

        primaryStage.setTitle("Chat - " + currentUser.getUsername());
        primaryStage.setScene(new Scene(mainLayout, 900, 650));
        primaryStage.show();
        refreshNotificationCount();
    }

    // --- METODE DE STRUCTURARE UI ---

    private VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20, 20, 20, 20));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #E1BEE7; -fx-border-color: #7B1FA2; -fx-border-width: 0 2 0 0;");

        Label title = new Label("CONTACTS");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #4A148C;");

        userListView = new ListView<>();
        userListView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
        setupUserListFactory(); // Metoda separata pentru design-ul listei

        userListView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            selectedContact = newV;
            loadMessages();
        });

        // Buton Logout
        Button logoutBtn = new Button("LOGOUT");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle("-fx-background-color: #7B1FA2; -fx-text-fill: white; -fx-background-radius: 15; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> {
            new LoginGUI().start(new Stage());
            stage.close();
        });

        //LAB 12
        Button addFriendBtn = new Button("➕ ADD FRIEND");
        addFriendBtn.setMaxWidth(Double.MAX_VALUE);
        addFriendBtn.setStyle("-fx-background-color: #BA68C8; -fx-text-fill: white; -fx-font-weight: bold;");
        addFriendBtn.setOnAction(e -> openAddFriendDialog());

        notificationsBtn = new Button("🔔 NOTIFICATIONS (0)");
        notificationsBtn.setMaxWidth(Double.MAX_VALUE);
        notificationsBtn.setStyle("-fx-background-color: #BA68C8; -fx-text-fill: white; -fx-font-weight: bold;");
        notificationsBtn.setOnAction(e -> openNotificationsDialog());
        //

        loadUsers();
        VBox.setVgrow(userListView, Priority.ALWAYS);
        sidebar.getChildren().addAll(title, addFriendBtn, notificationsBtn, userListView, logoutBtn);
        return sidebar;
    }

    private ScrollPane createChatArea() {
        chatMessagesBox = new VBox(15);
        chatMessagesBox.setPadding(new Insets(25, 25, 25, 25));
        chatMessagesBox.setStyle("-fx-background-color: transparent;");

        scrollPane = new ScrollPane(chatMessagesBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #FDF5E6; -fx-background-color: #FDF5E6; -fx-border-color: transparent;");
        return scrollPane;
    }

    private VBox createBottomArea() {
        // Bara de Reply (apare doar la click pe mesaj)
        replyPreviewBar = new HBox(10);
        replyPreviewBar.setPadding(new Insets(10, 15, 10, 15));
        replyPreviewBar.setStyle("-fx-background-color: #CE93D8; -fx-border-color: #7B1FA2; -fx-border-width: 1 0 0 0;");
        replyPreviewBar.setAlignment(Pos.CENTER_LEFT);
        replyPreviewBar.setVisible(false);
        replyPreviewBar.setManaged(false);

        replyContentLabel = new Label("");
        replyContentLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        Button cancelReply = new Button("✕");
        cancelReply.setStyle("-fx-background-color: white; -fx-text-fill: #7B1FA2; -fx-background-radius: 15; -fx-cursor: hand;");
        cancelReply.setOnAction(e -> hideReplyBar());

        replyPreviewBar.getChildren().addAll(new Label("↩"), replyContentLabel, new Region(), cancelReply);
        HBox.setHgrow(replyContentLabel, Priority.ALWAYS);

        // Input Box
        HBox inputBox = new HBox(10);
        inputBox.setPadding(new Insets(15, 15, 15, 15));
        inputBox.setStyle("-fx-background-color: #FDF5E6;");

        messageField = new TextField();
        messageField.setPromptText("Write a message...");
        messageField.setPrefHeight(40);
        messageField.setStyle("-fx-background-radius: 20; -fx-border-color: #7B1FA2; -fx-border-radius: 20;");
        HBox.setHgrow(messageField, Priority.ALWAYS);

        Button sendBtn = new Button("SEND");
        sendBtn.setPrefHeight(40);
        sendBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-weight: bold;");
        sendBtn.setOnAction(e -> handleSendMessage());

        inputBox.getChildren().addAll(messageField, sendBtn);
        return new VBox(replyPreviewBar, inputBox);
    }

    // --- LOGICA FUNCTIONALA ---

    private void setupUserListFactory() {
        userListView.setCellFactory(lv -> new ListCell<User>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item.getUsername());
                    setPadding(new Insets(10, 10, 10, 10));
                    if (isSelected()) {
                        setStyle("-fx-background-color: #7B1FA2; -fx-text-fill: white; -fx-background-radius: 10;");
                    } else {
                        setStyle("-fx-text-fill: #4A148C; -fx-background-color: transparent;");
                    }
                }
            }
        });
    }

    private void addMessageBubble(Message msg) {
        boolean isMine = msg.getFrom().getId() == currentUser.getId();
        HBox container = new HBox();
        container.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        container.setPadding(new Insets(5, 10, 5, 10));

        VBox bubbleStack = new VBox(2);
        bubbleStack.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Afisare Reply in Bula
        if (msg.getReply() != null) {
            Label replyHeader = new Label("↩ " + msg.getReply().getMessage());
            replyHeader.setFont(Font.font("Segoe UI", 11));
            replyHeader.setStyle("-fx-text-fill: #7B1FA2; -fx-padding: 0 5 0 5; -fx-font-weight: bold;");
            bubbleStack.getChildren().add(replyHeader);
        }

        Label mainText = new Label(msg.getMessage());
        mainText.setWrapText(true);
        mainText.setMaxWidth(400);
        mainText.setPadding(new Insets(10, 15, 10, 15));

        if (isMine) {
            mainText.setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #1B5E20; -fx-background-radius: 18 18 2 18;");
        } else {
            mainText.setStyle("-fx-background-color: #E1BEE7; -fx-text-fill: #4A148C; -fx-background-radius: 18 18 18 2;");
        }

        // Activare Reply la click pe mesaj
        mainText.setOnMouseClicked(e -> {
            selectedMessageForReply = msg;
            replyContentLabel.setText("Replying to: " + msg.getMessage());
            replyPreviewBar.setVisible(true);
            replyPreviewBar.setManaged(true);
        });

        bubbleStack.getChildren().add(mainText);
        container.getChildren().add(bubbleStack);
        chatMessagesBox.getChildren().add(container);
    }

    private void handleSendMessage() {
        String text = messageField.getText().trim();
        if (text.isEmpty() || selectedContact == null) return;
        Message msg = new Message(currentUser, Collections.singletonList(selectedContact), text, LocalDateTime.now(), selectedMessageForReply);
        try {
            MainApplication.applicationService.saveMessage(msg);
            messageField.clear();
            hideReplyBar();
            loadMessages();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void hideReplyBar() {
        selectedMessageForReply = null;
        replyPreviewBar.setVisible(false);
        replyPreviewBar.setManaged(false);
    }

    private void loadUsers() {
        userListView.setItems(FXCollections.observableArrayList(MainApplication.applicationService.getFriendsForUser(currentUser.getId())));
    }


    private void loadMessages() {
        chatMessagesBox.getChildren().clear();
        if (selectedContact == null) return;
        List<Message> conversation = MainApplication.applicationService.getMessagesBetween(currentUser.getId(), selectedContact.getId());
        for (Message m : conversation) { addMessageBubble(m); }
        scrollPane.setVvalue(1.0);
    }


    //LAB 12

    private void openAddFriendDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Friend");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #FDF5E6;"); // Păstrăm culoarea ta originală

        // Obținem lista de utilizatori care nu sunt prieteni
        List<User> potentialFriends = MainApplication.applicationService.getNonFriends(currentUser.getId());

        ListView<User> userListView = new ListView<>(FXCollections.observableArrayList(potentialFriends));
        userListView.setPrefHeight(200);

        // Aplicăm un Factory pentru a vedea doar username-ul în listă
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

        // Dezactivăm butonul dacă nu este selectat nimeni
        sendBtn.disableProperty().bind(userListView.getSelectionModel().selectedItemProperty().isNull());

        sendBtn.setOnAction(e -> {
            User selected = userListView.getSelectionModel().getSelectedItem();
            if(selected != null) {
                // AICI apelăm service-ul pentru a salva cererea în DB cu status 'pending'
                boolean success = MainApplication.applicationService.sendFriendRequest(currentUser.getId(), selected.getUsername());
                if(success) {
                    System.out.println("Cerere trimisă către: " + selected.getUsername());
                    dialog.close();
                } else {
                    System.out.println("Eroare la trimiterea cererii.");
                }
            }
        });

        layout.getChildren().addAll(new Label("Select a user to invite:"), userListView, sendBtn);

        // Ajustăm dimensiunea ferestrei pentru a cuprinde lista
        dialog.setScene(new Scene(layout, 300, 350));
        dialog.show();
    }

    private void openNotificationsDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Friend Requests");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.setStyle("-fx-background-color: #E1BEE7;");

        // Luam lista de cereri 'pending' din DB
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
                    loadUsers(); // Reincarcam lista de contacte pentru ca avem un prieten nou
                    refreshNotificationCount();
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

    public BorderPane getSimplifiedChatView() {
        BorderPane chatView = new BorderPane();
        chatView.setStyle("-fx-background-color: #FDF5E6;");

        // Sidebar cu DOAR lista de contacte
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #E1BEE7;");

        Label title = new Label("MESSAGES");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A148C;");

        // Folosim ListView-ul din ChatGUI
        userListView = new ListView<>();
        setupUserListFactory();
        loadUsers();

        userListView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            selectedContact = newV;
            loadMessages();
        });

        sidebar.getChildren().addAll(title, userListView);
        chatView.setLeft(sidebar);

        // Chat Area și Bottom Area
        chatView.setCenter(createChatArea());
        chatView.setBottom(createBottomArea());

        return chatView;
    }
}