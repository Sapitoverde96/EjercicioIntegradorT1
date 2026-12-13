package com.cesur.valciro.presentation.controllers;

import com.cesur.valciro.business.models.Company;
import com.cesur.valciro.business.models.Contact;
import com.cesur.valciro.business.models.Offer;
import com.cesur.valciro.business.services.ContactService;
import com.cesur.valciro.presentation.ViewManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de contactos profesionales.
 */
public class ContactController implements Initializable {

    @FXML
    private TableView<Contact> tvContacts;

    @FXML
    private TableColumn<Contact, String> tcName;

    @FXML
    private TableColumn<Contact, String> tcEmail;

    @FXML
    private TableColumn<Contact, String> tcPhone;

    @FXML
    private TableColumn<Contact, String> tcCompany;

    @FXML
    private TableColumn<Contact, String> tcPosition;

    @FXML
    private TableColumn<Contact, LocalDate> tcDate;

    @FXML
    private TextField tfName;

    @FXML
    private TextField tfEmail;

    @FXML
    private TextField tfPhone;

    @FXML
    private TextField tfPosition;

    @FXML
    private ChoiceBox<Company> cbCompany;

    @FXML
    private DatePicker dpDate;

    @FXML
    private TextArea taNotes;

    @FXML
    private ChoiceBox<Offer> cbOffer;

    @FXML
    private TableView<Offer> tvLinkedOffers;

    @FXML
    private TableColumn<Offer, String> tcLinkedOffer;

    @FXML
    private TableColumn<Offer, String> tcLinkedCompany;

    @FXML
    private Label lbFormTitle;

    private final ContactService service;

    private Contact editingContact;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @Override
    public void initialize(
            URL location, ResourceBundle resources) {

        setUpTables();
        setUpChoices();

        tvContacts.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        fillForm(newValue);
                    }
                });

        try {

            loadContacts();
            newContact(null);

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
    }

    private void setUpTables() {

        tcName.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getName()));

        tcEmail.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getEmail()));

        tcPhone.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getPhone()));

        tcCompany.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getCompany().getName()));

        tcPosition.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getPosition()));

        tcDate.setCellValueFactory(row ->
                new SimpleObjectProperty<>(
                        row.getValue().getDate()));

        tcLinkedOffer.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getTitle()));

        tcLinkedCompany.setCellValueFactory(row ->
                new SimpleStringProperty(
                        row.getValue().getCompany().getName()));
    }

    private void setUpChoices() {

        cbCompany.setConverter(new StringConverter<Company>() {

            @Override
            public String toString(Company company) {

                return company == null
                        ? "" : company.getName();
            }

            @Override
            public Company fromString(String value) {
                return null;
            }
        });

        cbOffer.setConverter(new StringConverter<Offer>() {

            @Override
            public String toString(Offer offer) {

                return offer == null ? "" :
                        offer.getTitle() + " - "
                                + offer.getCompany().getName()
                                + " (#" + offer.getId() + ")";
            }

            @Override
            public Offer fromString(String value) {
                return null;
            }
        });
    }

    private void loadContacts() {

        ContactService.ContactData data =
                service.loadData();

        tvContacts.getItems().setAll(data.contacts());

        cbCompany.getItems().setAll(data.companies());

        cbOffer.getItems().setAll(data.offers());
    }

    private void fillForm(Contact contact) {

        editingContact = contact;

        lbFormTitle.setText("Editar contacto");

        tfName.setText(contact.getName());
        tfEmail.setText(contact.getEmail());
        tfPhone.setText(contact.getPhone());
        tfPosition.setText(contact.getPosition());
        dpDate.setValue(contact.getDate());
        taNotes.setText(contact.getNotes());

        cbCompany.getItems().stream()
                .filter(company -> company.getId()
                        .equals(contact.getCompany().getId()))
                .findFirst()
                .ifPresent(cbCompany::setValue);

        cbOffer.setValue(null);

        try {

            loadLinkedOffers();

        } catch (RuntimeException exception) {

            tvLinkedOffers.getItems().clear();
            showError(exception.getMessage());
        }
    }

    private void loadLinkedOffers() {

        tvLinkedOffers.getItems().setAll(
                service.findLinkedOffers(
                        editingContact.getId())
        );
    }

    @FXML
    public void newContact(ActionEvent actionEvent) {

        editingContact = null;

        tvContacts.getSelectionModel().clearSelection();

        lbFormTitle.setText("Nuevo contacto");

        tfName.clear();
        tfEmail.clear();
        tfPhone.clear();
        tfPosition.clear();
        taNotes.clear();

        cbCompany.setValue(null);
        cbOffer.setValue(null);

        dpDate.setValue(LocalDate.now());

        tvLinkedOffers.getItems().clear();
    }

    @FXML
    public void saveContact(ActionEvent actionEvent) {

        try {

            Contact contact = new Contact();

            if (editingContact != null) {
                contact.setId(editingContact.getId());
            }

            contact.setName(tfName.getText().trim());
            contact.setEmail(tfEmail.getText().trim());
            contact.setPhone(tfPhone.getText().trim());
            contact.setPosition(tfPosition.getText().trim());
            contact.setCompany(cbCompany.getValue());
            contact.setDate(dpDate.getValue());
            contact.setNotes(taNotes.getText().trim());

            service.save(contact);

            loadContacts();

            newContact(null);

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
    }

    @FXML
    public void deleteContact(ActionEvent actionEvent) {

        Contact selected = tvContacts
                .getSelectionModel().getSelectedItem();

        if (selected == null) {

            showError("Selecciona un contacto.");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Quieres eliminar el contacto "
                        + selected.getName() + "?",
                ButtonType.OK,
                ButtonType.CANCEL
        );

        if (alert.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {

            service.deleteById(selected.getId());

            loadContacts();

            newContact(null);

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
    }

    @FXML
    public void linkOffer(ActionEvent actionEvent) {

        Offer offer = cbOffer.getValue();

        if (editingContact == null || offer == null) {

            showError("Selecciona un contacto y una candidatura.");
            return;
        }

        try {

            service.changeLink(
                    editingContact.getId(),
                    offer.getId(),
                    true
            );

            loadLinkedOffers();

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
    }

    @FXML
    public void unlinkOffer(ActionEvent actionEvent) {

        Offer offer = tvLinkedOffers
                .getSelectionModel().getSelectedItem();

        if (editingContact == null || offer == null) {

            showError("Selecciona una candidatura vinculada.");
            return;
        }

        try {

            service.changeLink(
                    editingContact.getId(),
                    offer.getId(),
                    false
            );

            loadLinkedOffers();

        } catch (RuntimeException exception) {

            showError(exception.getMessage());
        }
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

    private void showError(String message) {

        new Alert(
                Alert.AlertType.ERROR,
                message
        ).showAndWait();
    }
}
