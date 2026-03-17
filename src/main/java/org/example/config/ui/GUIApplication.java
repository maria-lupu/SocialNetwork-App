// src/main/java/org/example/config/ui/GUIApplication.java
package org.example.config.ui;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.cell.TextFieldTableCell;

import javafx.util.StringConverter;
import org.example.config.MainApplication;
import org.example.config.domain.*;
import org.example.config.service.Service;
import org.example.config.Exception.*;
import org.example.config.paging.Page;
import org.example.config.paging.Pageable;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GUIApplication extends Application {

    private Service service;

    // --- VARIABILE PENTRU PAGINARE ---
    private int currentPageUsers = 1;
    private int currentPageFriends = 1;
    private final int PAGE_SIZE = 2;
    private int totalPagesUsers = 1;
    private int totalPagesFriends = 1;

    // Elementele UI necesare pentru paginare - USERS
    private Stage userViewStage;
    private TableView<User> userTableView;
    private Label userPageStatusLabel;
    private Button userBtnPrevious;
    private Button userBtnNext;

    // Elementele UI necesare pentru paginare - FRIENDSHIPS
    private Stage friendsViewStage;
    private TableView<Friendship> friendsTableView;
    private Label friendsPageStatusLabel;
    private Button friendsBtnPrevious;
    private Button friendsBtnNext;
    // ---------------------------------

    // Date
    private final ObservableList<Duck> toateRatele = FXCollections.observableArrayList();

    // Componente folosite în dialogul de filtrare
    private ComboBox<DuckType> duckTypeComboBox;
    private TableView<Duck> duckTableView;

    // --- 1. Inițializarea și Preluarea Service-ului ---
    @Override
    public void init() throws Exception {
        this.service = MainApplication.applicationService;
        super.init();
    }

    // --- 2. Metoda Start ---
    @Override
    public void start(Stage primaryStage) {
        if (service == null) {
            showAlert(Alert.AlertType.ERROR, "Eroare Fatala", "Serviciul nu a fost inițializat corect.");
            return;
        }

        loadDucksData();

        // Eticheta: "Menu"
        Label welcomeLabel = new Label("Menu");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 10 0 20 0;");

        // Secțiunile cu butoane aranjate vertical
        VBox userSection = createUserButtonsSection();
        VBox friendshipSection = createFriendshipButtonsSection();

        // Layout-ul Principal (VBox)
        VBox mainLayout = new VBox(30, welcomeLabel, userSection, friendshipSection);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.TOP_CENTER);

        Scene scene = new Scene(mainLayout, 400, 650);
        primaryStage.setTitle("Duck Social Network - GUI");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- 3. Metode Ajutătoare pentru Layout și Butoane  ---

    /** Creează un Button, îi setează acțiunea și returnează obiectul Button. */
    private Button createActionButton(String text, EventHandler<ActionEvent> handler) {
        Button btn = new Button(text);
        btn.setPrefWidth(250);
        btn.setOnAction(handler);
        return btn;
    }

    private VBox createUserButtonsSection() {
        Label title = new Label("1. Users operation & view");
        title.setStyle("-fx-font-weight: bold; -fx-underline: true; -fx-padding: 0 0 10 0;");

        HBox buttonContainer = new HBox();
        buttonContainer.setAlignment(Pos.CENTER);

        // Grupăm butoanele de acțiune
        VBox actionButtons = new VBox(5);
        actionButtons.getChildren().addAll(
                createActionButton("Add Person", e -> handleOpenAddPersonDialog()),
                createActionButton("Add Duck", e -> handleOpenAddDuckDialog()),
                createActionButton("Remove User", e -> handleOpenRemoveUserDialog())
        );

        // Grupăm butoanele de vizualizare
        VBox viewButtons = new VBox(5);
        viewButtons.setPadding(new Insets(15, 0, 0, 0));
        viewButtons.getChildren().addAll(
                createActionButton("Filter Ducks", e -> handleOpenFilterDucksWindow()),
                createActionButton("Show All Users", e -> handleShowAllUsers()) // Actualizat textul
        );

        VBox allButtons = new VBox(actionButtons, viewButtons);
        buttonContainer.getChildren().add(allButtons);

        VBox section = new VBox(10, title, buttonContainer);
        section.setAlignment(Pos.TOP_CENTER);
        return section;
    }

    private VBox createFriendshipButtonsSection() {
        Label title = new Label("2. Friendships operations");
        title.setStyle("-fx-font-weight: bold; -fx-underline: true; -fx-padding: 15 0 10 0;");

        HBox buttonContainer = new HBox();
        buttonContainer.setAlignment(Pos.CENTER);

        // Grupăm butoanele de acțiune
        VBox actionButtons = new VBox(5);
        actionButtons.getChildren().addAll(
                createActionButton("Add Friendship", e -> handleOpenAddFriendshipDialog()),
                createActionButton("Remove Friendship", e -> handleOpenRemoveFriendshipDialog())
        );

        // Grupăm butoanele de analiză
        VBox viewButtons = new VBox(5);
        viewButtons.setPadding(new Insets(15, 0, 0, 0));
        viewButtons.getChildren().addAll(
                createActionButton("Show Friendships", e -> handleShowFriendships()), // Actualizat textul
                createActionButton("Nr. Communities", e -> handleNumberOfCommunities()),
                createActionButton("Sociable Community", e -> handleMostSociableCommunity())
        );

        VBox allButtons = new VBox(actionButtons, viewButtons);
        buttonContainer.getChildren().add(allButtons);

        VBox section = new VBox(10, title, buttonContainer);
        section.setAlignment(Pos.TOP_CENTER);
        return section;
    }

    // --- 4. Utilitare pentru Mesaje și Excepții ---

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void handleException(Exception e) {
        Alert.AlertType type = Alert.AlertType.ERROR;
        String title = "Eroare Operație";
        String message;

        if (e instanceof NotFoundException || e instanceof DuplicateException || e instanceof ValidationException || e instanceof UnsupportedOperationException) {
            message = e.getMessage();
        } else {
            message = "Eroare neașteptată: " + e.getMessage();
        }
        showAlert(type, title, message);
    }

    // --- 5. Metode Utilitare pentru Dialoguri Modale (Input & View) ---

    /** Creează și afișează un dialog modal cu buton de SALVARE */
    private void createAndShowDialog(String title, Pane contentPane, Runnable onSaveAction) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        VBox dialogLayout = new VBox(20, contentPane);
        dialogLayout.setPadding(new Insets(10));

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> {
            try {
                onSaveAction.run();
                dialogStage.close();
                loadDucksData();
            } catch (Exception ex) {
                handleException(ex);
            }
        });

        HBox buttonBox = new HBox(saveButton);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        dialogLayout.getChildren().add(buttonBox);

        Scene scene = new Scene(dialogLayout);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /** Creează și afișează un dialog modal cu buton de ÎNCHIDERE (pentru vizualizare) */
    private void createAndShowViewDialog(String title, Pane contentPane, double width, double height) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        VBox dialogLayout = new VBox(10, contentPane);
        dialogLayout.setPadding(new Insets(10));

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> dialogStage.close());

        dialogLayout.getChildren().add(closeButton);

        Scene scene = new Scene(dialogLayout, width, height);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    private void createAndShowViewDialog(String title, Pane contentPane) {
        // Dimensiuni standard
        createAndShowViewDialog(title, contentPane, 650, 450);
    }

    /** Creează și afișează un dialog modal CU RETURNAREA STAGE-ULUI (pentru paginare) */
    private Stage createAndShowPagingViewDialog(String title, Pane contentPane, double width, double height) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        VBox dialogLayout = new VBox(10, contentPane);
        dialogLayout.setPadding(new Insets(10));

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> dialogStage.close());

        dialogLayout.getChildren().add(closeButton);

        Scene scene = new Scene(dialogLayout, width, height);
        dialogStage.setScene(scene);
        dialogStage.show();

        return dialogStage; // Returnăm Stage-ul
    }


    // --- 6. Logica pentru Fereastra Separata de Filtrare (Ducks) ---

    private void loadDucksData() {
        try {
            toateRatele.setAll(service.getAllDucks());
        } catch (Exception e) {}
    }

    private void handleOpenFilterDucksWindow() {
        duckTypeComboBox = createFilterComboBox();
        duckTableView = createTableViewForDucks();

        duckTypeComboBox.setOnAction(e -> handleFilterByTip());
        handleFilterByTip();

        HBox filterBox = new HBox(10, new Label("Type Filter:"), duckTypeComboBox);
        filterBox.setPadding(new Insets(10, 10, 0, 10));

        VBox dialogContent = new VBox(10, filterBox, duckTableView);
        VBox.setVgrow(duckTableView, Priority.ALWAYS);

        createAndShowViewDialog("Filter Ducks", dialogContent);
    }

    private ComboBox<DuckType> createFilterComboBox() {
        ComboBox<DuckType> comboBox = new ComboBox<>();
        comboBox.getItems().add(null);
        comboBox.getItems().addAll(Arrays.asList(DuckType.values()));
        comboBox.getSelectionModel().selectFirst();
        comboBox.setConverter(new StringConverter<DuckType>() {
            @Override public String toString(DuckType object) { return (object == null) ? "All types" : object.toString(); }
            @Override public DuckType fromString(String string) { return null; }
        });
        return comboBox;
    }

    private TableView<Duck> createTableViewForDucks() {
        TableView<Duck> tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Duck, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));

        TableColumn<Duck, String> numeColumn = new TableColumn<>("Username");
        numeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getUsername()));

        TableColumn<Duck, DuckType> tipColumn = new TableColumn<>("Type");
        tipColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getType()));

        TableColumn<Duck, Double> speedColumn = new TableColumn<>("Speed");
        speedColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSpeed()));

        TableColumn<Duck, Double> enduranceColumn = new TableColumn<>("Endurance");
        enduranceColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getEndurance()));

        tableView.getColumns().addAll(idColumn, numeColumn, tipColumn, speedColumn, enduranceColumn);
        tableView.setItems(toateRatele);
        return tableView;
    }

    private void handleFilterByTip() {
        if (duckTypeComboBox == null || duckTableView == null) return;

        DuckType selectedType = duckTypeComboBox.getSelectionModel().getSelectedItem();

        if (selectedType == null) {
            duckTableView.setItems(toateRatele);
        } else {
            ObservableList<Duck> filteredList = FXCollections.observableArrayList();
            filteredList.setAll(service.getAllFilterDucks(selectedType.toString()));

            duckTableView.setItems(filteredList);
        }
    }

    // --- 7. Implementarea Vizualizărilor ca Tabel (Show Users - PAGINAT) ---

    private void handleShowAllUsers() {
        // Resetăm starea la deschiderea ferestrei
        currentPageUsers = 1;

        // 1. Crearea TableView și a coloanelor
        userTableView = new TableView<>();
        userTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));

        TableColumn<User, String> userColumn = new TableColumn<>("Username");
        userColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getUsername()));

        TableColumn<User, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getClass().getSimpleName()));

        userTableView.getColumns().addAll(idColumn, userColumn, typeColumn);

        // 2. Crearea Controalelor de Paginare
        userPageStatusLabel = new Label("Page...");
        userBtnPrevious = new Button("<< Previous");
        userBtnNext = new Button("Next >>");

        userBtnPrevious.setOnAction(e -> handlePreviousUserPage());
        userBtnNext.setOnAction(e -> handleNextUserPage());

        HBox paginationBox = new HBox(20, userBtnPrevious, userPageStatusLabel, userBtnNext);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setPadding(new Insets(10, 0, 0, 0));

        // 3. Layout Final și Afișare
        VBox dialogContent = new VBox(10, userTableView, paginationBox);
        VBox.setVgrow(userTableView, Priority.ALWAYS);

        // Deschidem fereastra, folosind noua metodă care returnează Stage-ul
        userViewStage = createAndShowPagingViewDialog("All Users", dialogContent, 650, 180);

        // 4. Încărcăm prima pagină
        loadUsersPage();
    }

    // --- LOGICĂ PAGINARE USERI ---

    private void loadUsersPage() {
        try {
            Pageable pageable = new Pageable(currentPageUsers, PAGE_SIZE);
            Page<User> page = service.getUsersPage(pageable);

            List<User> users = page.getContent();
            int totalItems = page.getTotalCount();

            totalPagesUsers = (int) Math.ceil((double) totalItems / PAGE_SIZE);

            userTableView.getItems().setAll(FXCollections.observableArrayList(users));
            updateUserNavigationState();

        } catch (UnsupportedOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Eroare Paginare", "Funcția de paginare a utilizatorilor nu este suportată de repository-ul curent.");
            if (userViewStage != null) userViewStage.close();
        } catch (Exception e) {
            handleException(e);
        }
    }

    private void handlePreviousUserPage() {
        if (currentPageUsers > 1) {
            currentPageUsers--;
            loadUsersPage();
        }
    }

    private void handleNextUserPage() {
        if (currentPageUsers < totalPagesUsers) {
            currentPageUsers++;
            loadUsersPage();
        }
    }

    private void updateUserNavigationState() {
        userPageStatusLabel.setText("Pagina " + currentPageUsers + " din " + totalPagesUsers);
        userBtnPrevious.setDisable(currentPageUsers <= 1);
        userBtnNext.setDisable(currentPageUsers >= totalPagesUsers);
    }

    /**
     * Tabel care afișează informațiile detaliate ale ambilor utilizatori în celule (PAGINAT).
     */
    private void handleShowFriendships() {
        currentPageFriends = 1; // Resetăm starea la deschiderea ferestrei

        // 1. Crearea TableView și a coloanelor
        friendsTableView = new TableView<>();
        friendsTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // COLOANA UTILIZATOR 1
        TableColumn<Friendship, String> user1Column = new TableColumn<>("Utilizator 1 (Detaliat)");
        user1Column.setCellValueFactory(data -> {
            User u1 = data.getValue().getU1();
            String info = String.format("ID: %d\nUsername: %s\nTip: %s", u1.getId(), u1.getUsername(), u1.getClass().getSimpleName());
            return new ReadOnlyStringWrapper(info);
        });
        user1Column.setCellFactory(tc -> new TextFieldTableCell<Friendship, String>() {
            @Override public void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(item);
                setGraphic(null);
            }
        });
        user1Column.setMinWidth(250);


        // COLOANA UTILIZATOR 2
        TableColumn<Friendship, String> user2Column = new TableColumn<>("Utilizator 2 (Detaliat)");
        user2Column.setCellValueFactory(data -> {
            User u2 = data.getValue().getU2();
            String info = String.format("ID: %d\nUsername: %s\nTip: %s", u2.getId(), u2.getUsername(), u2.getClass().getSimpleName());
            return new ReadOnlyStringWrapper(info);
        });
        user2Column.setCellFactory(tc -> new TextFieldTableCell<Friendship, String>() {
            @Override public void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(item);
                setGraphic(null);
            }
        });
        user2Column.setMinWidth(250);

        friendsTableView.getColumns().addAll(user1Column, user2Column);

        // 2. Crearea Controalelor de Paginare
        friendsPageStatusLabel = new Label("Page...");
        friendsBtnPrevious = new Button("<< Previous");
        friendsBtnNext = new Button("Next >>");

        friendsBtnPrevious.setOnAction(e -> handlePreviousFriendsPage());
        friendsBtnNext.setOnAction(e -> handleNextFriendsPage());

        HBox paginationBox = new HBox(20, friendsBtnPrevious, friendsPageStatusLabel, friendsBtnNext);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setPadding(new Insets(10, 0, 0, 0));

        // 3. Layout Final și Afișare
        VBox dialogContent = new VBox(10, friendsTableView, paginationBox);
        VBox.setVgrow(friendsTableView, Priority.ALWAYS);

        // Deschidem fereastra
        friendsViewStage = createAndShowPagingViewDialog("Toate Prieteniile", dialogContent, 850, 450);

        // 4. Încărcăm prima pagină
        loadFriendsPage();
    }

    // --- LOGICĂ PAGINARE PRIETENII ---

    private void loadFriendsPage() {
        try {
            Pageable pageable = new Pageable(currentPageFriends, PAGE_SIZE);
            Page<Friendship> page = service.getFriendshipsPage(pageable);

            List<Friendship> friendships = page.getContent();
            int totalItems = page.getTotalCount();

            totalPagesFriends = (int) Math.ceil((double) totalItems / PAGE_SIZE);

            friendsTableView.getItems().setAll(FXCollections.observableArrayList(friendships));
            updateFriendsNavigationState();

        } catch (UnsupportedOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Eroare Paginare", "Funcția de paginare a prieteniilor nu este suportată de repository-ul curent.");
            if (friendsViewStage != null) friendsViewStage.close();
        } catch (Exception e) {
            handleException(e);
        }
    }

    private void handlePreviousFriendsPage() {
        if (currentPageFriends > 1) {
            currentPageFriends--;
            loadFriendsPage();
        }
    }

    private void handleNextFriendsPage() {
        if (currentPageFriends < totalPagesFriends) {
            currentPageFriends++;
            loadFriendsPage();
        }
    }

    private void updateFriendsNavigationState() {
        friendsPageStatusLabel.setText("Pagina " + currentPageFriends + " din " + totalPagesFriends);
        friendsBtnPrevious.setDisable(currentPageFriends <= 1);
        friendsBtnNext.setDisable(currentPageFriends >= totalPagesFriends);
    }


    // --- 8. Implementarea Dialogurilor de Acțiune (Add/Remove) ---

    private void handleOpenAddDuckDialog() {
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        TextField emailField = new TextField();
        ComboBox<DuckType> typeComboBox = new ComboBox<>(FXCollections.observableArrayList(DuckType.values()));
        TextField speedField = new TextField();
        TextField enduranceField = new TextField();

        grid.addRow(0, new Label("Username:"), usernameField);
        grid.addRow(1, new Label("Password:"), passwordField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("Tip Rață:"), typeComboBox);
        grid.addRow(4, new Label("Speed:"), speedField);
        grid.addRow(5, new Label("Endurance:"), enduranceField);

        createAndShowDialog("Add Duck", grid, () -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String email = emailField.getText();
            DuckType type = typeComboBox.getValue();
            double speed = Double.parseDouble(speedField.getText());
            double endurance = Double.parseDouble(enduranceField.getText());

            if (type == null) throw new ValidationException("Select duck type.");

            Duck duck;
            switch(type) {
                case SWIMMING -> duck = new SwimmingDuck(username, password, email, type, speed, endurance);
                case FLYING -> duck = new FlyingDuck(username, password, email, type, speed, endurance);
                case FLYING_AND_SWIMMING -> duck = new FlyingSwimmingDuck(username, password, email, type, speed, endurance);
                default -> throw new IllegalStateException("Unknow duck type.");
            }
            service.addUser(duck);
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Duck succesfully added!");
        });
    }

    private void handleOpenAddPersonDialog() {
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        TextField emailField = new TextField();
        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField birthDateField = new TextField();
        TextField ocupationField = new TextField();
        TextField empathyLevelField = new TextField();

        grid.addRow(0, new Label("Username:"), usernameField);
        grid.addRow(1, new Label("Password:"), passwordField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("First Name:"), firstNameField);
        grid.addRow(4, new Label("Last Name:"), lastNameField);
        grid.addRow(5, new Label("Birth Date(dd.MM.yyyy):"), birthDateField);
        grid.addRow(6, new Label("Ocupation:"), ocupationField);
        grid.addRow(7, new Label("Empathy level:"), empathyLevelField);

        createAndShowDialog("Add Person", grid, () -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String email = emailField.getText();
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String birthDate = birthDateField.getText();
            String ocupation = ocupationField.getText();
            int empathyLevel = Integer.parseInt(empathyLevelField.getText());

            Person person = new Person(username, password, email, firstName, lastName, birthDate, ocupation, empathyLevel);
            service.addUser(person);
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Person succesfully added!");
        });
    }

    private void handleOpenRemoveUserDialog() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        TextField idField = new TextField();
        grid.addRow(0, new Label("user ID to remove:"), idField);

        createAndShowDialog("Remove User", grid, () -> {
            long id = Long.parseLong(idField.getText());
            service.removeUser(id);
            showAlert(Alert.AlertType.INFORMATION, "Succes", "User successfully removed!");
        });
    }

    private void handleOpenAddFriendshipDialog() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        TextField id1Field = new TextField();
        TextField id2Field = new TextField();
        grid.addRow(0, new Label("ID User 1:"), id1Field);
        grid.addRow(1, new Label("ID User 2:"), id2Field);

        createAndShowDialog("Add Friendship", grid, () -> {
            long id1 = Long.parseLong(id1Field.getText());
            long id2 = Long.parseLong(id2Field.getText());
            service.addFriendship(id1, id2);
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Friendship successfully added!");
        });
    }

    private void handleOpenRemoveFriendshipDialog() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        TextField id1Field = new TextField();
        TextField id2Field = new TextField();
        grid.addRow(0, new Label("ID User 1:"), id1Field);
        grid.addRow(1, new Label("ID User 2:"), id2Field);

        createAndShowDialog("Remove Friendship", grid, () -> {
            long id1 = Long.parseLong(id1Field.getText());
            long id2 = Long.parseLong(id2Field.getText());
            service.removeFriendship(id1, id2);
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Friendship successfully removed!");
        });
    }

    // --- 9. Implementarea Funcționalităților de Analiză ---

    private void handleNumberOfCommunities() {
        try {
            int count = service.numberCommunities();
            showAlert(Alert.AlertType.INFORMATION, "Analiza Rețelei", "Number of comunities: " + count);
        } catch (Exception e) {
            handleException(e);
        }
    }

    // ... (în secțiunea 9. Implementarea Funcționalităților de Analiză) ...

    private void handleMostSociableCommunity() {
        try {
            // 1. Obținem lista de utilizatori din comunitatea cea mai sociabilă
            List<User> community = service.mostSociableCommunity();
            ObservableList<User> communityList = FXCollections.observableArrayList(community);

            if (communityList.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Most Sociable Community", "Rețeaua este goală sau nu s-a putut determina o comunitate.");
                return;
            }

            // 2. Crearea TableView pentru comunitate
            TableView<User> tableView = new TableView<>(communityList);
            tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            // 3. COLOANA ID
            TableColumn<User, Long> idColumn = new TableColumn<>("ID");
            idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
            idColumn.setMinWidth(60);
            idColumn.setMaxWidth(60);

            // 4. COLOANA DETALII UTILIZATOR (similar cu celula detaliată din Show Friendships)
            TableColumn<User, String> detailsColumn = new TableColumn<>("Member details");
            detailsColumn.setCellValueFactory(data -> {
                User u = data.getValue();
                String info = String.format("Username: %s\nTip Entitate: %s",
                        u.getUsername(),
                        u.getClass().getSimpleName());
                return new ReadOnlyStringWrapper(info);
            });

            // Aplicăm Cell Factory-ul pentru text multi-linie
            detailsColumn.setCellFactory(tc -> new TextFieldTableCell<User, String>() {
                @Override
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item);
                    }
                }
            });
            detailsColumn.setMinWidth(350);

            tableView.getColumns().addAll(idColumn, detailsColumn);

            VBox dialogContent = new VBox(tableView);
            VBox.setVgrow(tableView, Priority.ALWAYS);

            // 5. Afișarea în dialogul modal
            createAndShowViewDialog("Cea Mai Sociabilă Comunitate (" + communityList.size() + " membri)", dialogContent, 450, 450);

        } catch (Exception e) {
            handleException(e);
        }
    }
}