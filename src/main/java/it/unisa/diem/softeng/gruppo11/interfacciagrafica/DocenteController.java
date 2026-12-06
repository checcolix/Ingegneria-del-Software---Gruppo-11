package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.util.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @author sebastiano
 */
public class DocenteController implements Initializable {

    private DocenteModel model;

    @FXML private TextField searchDocenteCognomeField;
    @FXML private ComboBox<String> searchDocenteDipartimentoSelector;
    @FXML private Button confirmSearchDocente;
    @FXML private TextField createDocenteCognomeField;
    @FXML private TextField createDocenteEmailField;
    @FXML private ComboBox<String> createDocenteDipartimentoSelector;
    @FXML private Button InsertDocenteButton;
    @FXML private TextField filterNomeField;
    @FXML private TextField filterCognomeField;
    @FXML private TextField filterDipartimentoField;
    @FXML private TableView<Docente> tableFilterResult;
    @FXML private TableColumn<Docente, String> nomeClm;
    @FXML private TableColumn<Docente, String> cognomeClm;
    @FXML private TableColumn<Docente, String> emailClm;
    @FXML private TableColumn<Docente, String> dipartimentoClm;
    @FXML private TableColumn<Docente, String> azioniClm;

    /**
     * Initializes the controller class.
     * Qui il model NON è ancora disponibile: solo configurazione grafica.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Colonne: il nome della property corrisponde al getter (getNome -> "nome")
        nomeClm.setCellValueFactory(new PropertyValueFactory<>("nome"));
        cognomeClm.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        emailClm.setCellValueFactory(new PropertyValueFactory<>("email"));
        dipartimentoClm.setCellValueFactory(new PropertyValueFactory<>("dipartimento"));

        confirmSearchDocente.setOnAction(e -> {
            // prova: aggiunge un docente passando dal Model (aggiorna elenco, DB e tabella)
            //model.aggiungi(new Docente("Annecchiarico", "Checco", "checco@unisa.it", "DIEM", new ArrayList<String>()));
        });
    }

    /**
     * @brief Associa il Model al controller e collega la tabella alla lista osservabile
     * @pre il metodo non è già stato invocato
     */
    public void initModel(DocenteModel model) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        tableFilterResult.setItems(model.getLista()); // collegata una volta sola
    }
}