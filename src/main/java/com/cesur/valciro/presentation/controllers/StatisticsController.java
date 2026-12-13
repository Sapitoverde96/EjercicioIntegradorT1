package com.cesur.valciro.presentation.controllers;

import com.cesur.valciro.business.services.StatisticsService;
import com.cesur.valciro.business.services.StatisticsService.CountRow;
import com.cesur.valciro.business.services.StatisticsService.StatusRow;
import com.cesur.valciro.presentation.ViewManager;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Gestiona la pantalla de estadísticas.
 */
public class StatisticsController implements Initializable {

    @FXML
    private Label lbTotalOffers;

    @FXML
    private Label lbSuccessRate;

    @FXML
    private TableView<CountRow> tvCompanies;

    @FXML
    private TableColumn<CountRow, String> tcCompany;

    @FXML
    private TableColumn<CountRow, Long> tcCompanyCount;

    @FXML
    private TableView<StatusRow> tvStatuses;

    @FXML
    private TableColumn<StatusRow, String> tcStatus;

    @FXML
    private TableColumn<StatusRow, Long> tcStatusCount;

    @FXML
    private TableColumn<StatusRow, String> tcPercentage;

    @FXML
    private TableView<CountRow> tvMonths;

    @FXML
    private TableColumn<CountRow, String> tcMonth;

    @FXML
    private TableColumn<CountRow, Long> tcMonthCount;

    private final StatisticsService service;

    public StatisticsController(StatisticsService service) {
        this.service = service;
    }

    @Override
    public void initialize(
            URL location,
            ResourceBundle resources) {

        setUpTables();
        loadStatistics();
    }

    private void setUpTables() {

        tcCompany.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().label()));

        tcCompanyCount.setCellValueFactory(row ->
                new SimpleObjectProperty<>(
                        row.getValue().count()));

        tcStatus.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().label()));

        tcStatusCount.setCellValueFactory(row ->
                new SimpleObjectProperty<>(
                        row.getValue().count()));

        tcPercentage.setCellValueFactory(row ->
                new SimpleStringProperty(
                        String.format("%.2f %%",
                                row.getValue().percentage())));

        tcMonth.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().label()));

        tcMonthCount.setCellValueFactory(row ->
                new SimpleObjectProperty<>(
                        row.getValue().count()));
    }

    private void loadStatistics() {

        try {

            StatisticsService.Statistics statistics =
                    service.loadStatistics();

            lbTotalOffers.setText(
                    String.valueOf(statistics.totalOffers()));

            lbSuccessRate.setText(
                    String.format("%.2f %%",
                            statistics.successRate()));

            tvCompanies.getItems().setAll(
                    statistics.byCompany());

            tvStatuses.getItems().setAll(
                    statistics.byStatus());

            tvMonths.getItems().setAll(
                    statistics.byMonth());

        } catch (RuntimeException exception) {

            new Alert(
                    Alert.AlertType.ERROR,
                    "No se pudieron cargar las estadísticas: "
                            + exception.getMessage()
            ).showAndWait();
        }
    }

    @FXML
    public void refresh(ActionEvent actionEvent) {
        loadStatistics();
    }

    @FXML
    public void back(ActionEvent actionEvent) {

        ViewManager.changeToWithInjection(
                "offer-view",
                "Jobflow: Candidaturas"
        );
    }

    /**
     * Abre la pantalla de candidaturas.
     */
    @FXML
    public void goToOffers(ActionEvent actionEvent) {
        ViewManager.changeToWithInjection("offer-view", "Jobflow: Candidaturas");
    }

    /**
     * Abre la pantalla de empresas.
     */
    @FXML
    public void goToCompanies(ActionEvent actionEvent) {
        ViewManager.changeToWithInjection("company-view", "Jobflow: Empresas");
    }

    /**
     * Abre la pantalla de entrevistas.
     */
    @FXML
    public void goToInterviews(ActionEvent actionEvent) {
        ViewManager.openInterviewManager(null, null, false);
    }

    /**
     * Abre la pantalla de contactos.
     */
    @FXML
    public void goToContacts(ActionEvent actionEvent) {
        ViewManager.changeToWithInjection("contact-view", "Jobflow: Contactos profesionales");
    }

    /**
     * Abre la pantalla de estadísticas.
     */
    @FXML
    public void goToStatistics(ActionEvent actionEvent) {
        ViewManager.changeToWithInjection("statistics-view", "Jobflow: Estadísticas");
    }
}
