package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.util.*;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import javafx.beans.binding.*;
import javafx.beans.property.*;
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
    @FXML private TextField searchDocenteDipartimentoField;
    @FXML private Button confirmSearchDocente;
    @FXML private TextField createDocenteNomeField;
    @FXML private TextField createDocenteCognomeField;
    @FXML private TextField createDocenteEmailField;
    @FXML private TextField createDocenteDipartimentoField;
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
        
        BooleanProperty emailCheck = new SimpleBooleanProperty();
        emailCheck.bind(Bindings.createBooleanBinding(
        () -> createDocenteEmailField.getText().trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"),
        createDocenteEmailField.textProperty()));
        
        InsertDocenteButton.disableProperty().bind(
        createDocenteNomeField.textProperty().isEmpty()
            .or(createDocenteCognomeField.textProperty().isEmpty())
            .or(createDocenteDipartimentoField.textProperty().isEmpty())
            .or(emailCheck.not()));

        InsertDocenteButton.setOnAction(e -> {
            String nome = createDocenteNomeField.getText().trim();
            String cognome = createDocenteCognomeField.getText().trim();
            String email = createDocenteEmailField.getText().trim().toLowerCase();
            String dipartimento = createDocenteDipartimentoField.getText().trim();
            Docente newDocente = new Docente(nome, cognome, email, dipartimento, new ArrayList<String>());
            try {
                if (model.aggiungi(newDocente)) {
                    createDocenteNomeField.clear();
                    createDocenteCognomeField.clear();
                    createDocenteEmailField.clear();
                    createDocenteDipartimentoField.clear();
                } else {
                    // mostrare "Docente già presente" nella barra notifiche
                }
            } catch (RuntimeException ex) {   // DatabaseException è unchecked
                 ex.printStackTrace();
            }
        });
        
        confirmSearchDocente.setOnAction(e -> {
            //Campi vuoti -> scarica tutto
            if (StringUtils.isBlank(searchDocenteDipartimentoField.getText()) && StringUtils.isBlank(searchDocenteCognomeField.getText())){
                model.getLista().setAll(model.getElenco().getElementiTutti());
            }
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
        tableFilterResult.setItems(model.getLista());
    }
}