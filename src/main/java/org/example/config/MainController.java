package org.example.config;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import org.example.config.domain.Duck;
import org.example.config.domain.DuckType;
import org.example.config.service.Service; // Clasa Dvs. Service

import java.util.Arrays;
import java.util.stream.Collectors;

public class MainController {

    // == Elementele FXML (Trebuie sa se potriveasca cu fx:id="..." din FXML) ==
    @FXML private TableColumn<Duck, Long> idColumn;
    @FXML private TableView<Duck> rateTableView;
    @FXML private TableColumn<Duck, String> numeColumn;
    @FXML private TableColumn<Duck, DuckType> tipColumn;
    @FXML private TableColumn<Duck, Double> speedColumn;
    @FXML private TableColumn<Duck, Double> enduranceColumn;
    @FXML private ComboBox<DuckType> tipRataComboBox;

    // == Variabilele de Stare si Date ==
    private Service service; // Obiectul Service injectat
    private ObservableList<Duck> toateRatele = FXCollections.observableArrayList();


    /**
     * Metoda de Injectare de Dependente (Apelata din MainApplication.java)
     * Primeste Service-ul care contine RepoDB.
     */
    public void setService(Service service) {
        this.service = service;

        // 1. INCARCAREA DATELOR DIN BAZA DE DATE (via Service)
        // Se presupune ca Service.getAllDucks() returneaza List<Duck>
        try {
            toateRatele.setAll(service.getAllDucks());
        } catch (Exception e) {
            System.err.println("Eroare la incarcarea datelor: " + e.getMessage());
            // In caz de eroare DB, afiseaza lista goala.
        }

        // 2. Initializarea UI
        initTableView();
        initComboBox();
    }

    private void initTableView() {
        // Folosim PropertyValueFactory pentru a citi direct metodele get...()

        // Coloana Id (va apela getId() din clasa Duck)
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Coloana Nume (va apela getUsername() din clasa parinte User)
        numeColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

        // Coloana Tipul Ratei (va apela getType() din clasa Duck)
        tipColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Coloana Viteza (va apela getSpeed() din clasa Duck)
        speedColumn.setCellValueFactory(new PropertyValueFactory<>("speed"));

        // Coloana Endurance (va apela getEndurance() din clasa Duck)
        enduranceColumn.setCellValueFactory(new PropertyValueFactory<>("endurance"));


        // Seteaza lista initiala de date pentru tabel
        rateTableView.setItems(toateRatele);
    }

    private void initComboBox() {
        // Adauga optiunea 'null' in ComboBox (echivalent cu "Toate")
        tipRataComboBox.getItems().add(null);

        // Populeaza ComboBox cu toate valorile din enum-ul DuckType
        tipRataComboBox.getItems().addAll(Arrays.asList(DuckType.values()));

        // Seteaza textul de afisare pentru optiunea "Toate"
        tipRataComboBox.setConverter(new javafx.util.StringConverter<DuckType>() {
            @Override
            public String toString(DuckType object) {
                return (object == null) ? "Toate Tipurile" : object.toString();
            }

            @Override
            public DuckType fromString(String string) {
                return null;
            }
        });

        tipRataComboBox.getSelectionModel().selectFirst(); // Selecteaza "Toate Tipurile"
    }

    /**
     * Logica de filtrare, apelata automat la schimbarea selectiei în ComboBox
     * (onAction="#handleFilterByTip" din FXML)
     */
    @FXML
    protected void handleFilterByTip() {
        DuckType selectedType = tipRataComboBox.getSelectionModel().getSelectedItem();

        if (selectedType == null) {
            // Daca este selectat 'Toate' (null), afiseaza lista completa
            rateTableView.setItems(toateRatele);
        } else {
            // Filtreaza lista folosind tipul selectat
            ObservableList<Duck> filteredList = toateRatele.stream()
                    .filter(duck -> duck.getType() == selectedType)
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));

            // Actualizeaza TableView-ul
            rateTableView.setItems(filteredList);
        }
    }
}