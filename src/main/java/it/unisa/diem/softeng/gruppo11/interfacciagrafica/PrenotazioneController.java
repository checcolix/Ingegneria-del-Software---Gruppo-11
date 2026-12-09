
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import javafx.beans.Observable;
import javafx.beans.binding.*;
import javafx.beans.property.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import it.unisa.diem.softeng.gruppo11.eccezioni.*;

/**
 *
 * @author francesco bonito sebastiano centore
 */
public class PrenotazioneController implements Initializable{
    
    private DocenteModel docenteModel;
    private AulaModel aulaModel;
    
    @FXML
    private DatePicker cercaDataDisponibili;
    @FXML
    private Label cercaOraInizioLabel;
    @FXML
    private Spinner<Integer> cercaOraInizioDisponibileOre;
    @FXML
    private Spinner<Integer> cercaOraInizioDisponibileMin;
    @FXML
    private Label cercaOraFineLabel;
    @FXML
    private Spinner<Integer> cercaOraFineDisponibileOre;
    @FXML
    private Spinner<Integer> cercaOraFineDisponibileMin;
    @FXML
    private ComboBox<?> newPrenotazioneScegliAula;
    @FXML
    private ComboBox<?> newPrenotazioneScegliDocente;
    @FXML
    private RadioButton newPrenotazioneScegliCorsi;
    @FXML
    private ToggleGroup denominazione;
    @FXML
    private RadioButton newPrenotazioneTestoLibero;
    @FXML
    private TextField newPrenotazioneDenominazioneAttivita;
    @FXML
    private DatePicker newPrenotazioneData;
    @FXML
    private Spinner<Integer> newPrenotazioneOraInizioOre;
    @FXML
    private Spinner<Integer> newPrenotazioneOraInizioMin;
    @FXML
    private Spinner<Integer> newPrenotazioneOraFineOre;
    @FXML
    private Spinner<Integer> newPrenotazioneOraFineMin;
    @FXML
    private RadioButton NewPrenotazioneNoRicorrenza;
    @FXML
    private ToggleGroup ricorrenza;
    @FXML
    private RadioButton newPrenotazioneSiRicorrenza;
    @FXML
    private DatePicker newPrenotazioneTermineRicorrenza;
    @FXML
    private ComboBox<?> newPrenotazioneScegliAttivita;
    @FXML
    private MenuButton giornoRicorrenzaSelector;
    @FXML
    private RadioButton rbLunedi;
    @FXML
    private Spinner<Integer> spDalleOreLunedi;
    @FXML
    private Spinner<Integer> spDalleMinLunedi;
    @FXML
    private Spinner<Integer> spAlleOreLunedi;
    @FXML
    private Spinner<Integer> spAlleMinLunedi;
    @FXML
    private RadioButton rbMartedi;
    @FXML
    private Spinner<Integer> spDalleOreMartedi;
    @FXML
    private Spinner<Integer> spDalleMinMartedi;
    @FXML
    private Spinner<Integer> spAlleOreMartedi;
    @FXML
    private Spinner<Integer> spAlleMinMartedi;
    @FXML
    private RadioButton rbMercoledi;
    @FXML
    private Spinner<Integer> spDalleOreMercoledi;
    @FXML
    private Spinner<Integer> spDalleMinMercoledi;
    @FXML
    private Spinner<Integer> spAlleOreMercoledi;
    @FXML
    private Spinner<Integer> spAlleMinMercoledi;
    @FXML
    private RadioButton rbGiovedi;
    @FXML
    private Spinner<Integer> spDalleOreGiovedi;
    @FXML
    private Spinner<Integer> spDalleMinGiovedi;
    @FXML
    private Spinner<Integer> spAlleOreGiovedi;
    @FXML
    private Spinner<Integer> spAlleMinGiovedi;
    @FXML
    private RadioButton rbVenerdi;
    @FXML
    private Spinner<Integer> spDalleOreVenerdi;
    @FXML
    private Spinner<Integer> spDalleMinVenerdi;
    @FXML
    private Spinner<Integer> spAlleOreVenerdi;
    @FXML
    private Spinner<Integer> spAlleMinVenerdi;
    @FXML
    private RadioButton rbSabato;
    @FXML
    private Spinner<Integer> spDalleOreSabato;
    @FXML
    private Spinner<Integer> spDalleMinSabato;
    @FXML
    private Spinner<Integer> spAlleOreSabato;
    @FXML
    private Spinner<Integer> spAlleMinSabato;
    @FXML
    private RadioButton rbDomenica;
    @FXML
    private Spinner<Integer> spDalleOreDomenica;
    @FXML
    private Spinner<Integer> spDalleMinDomenica;
    @FXML
    private Spinner<Integer> spAlleOreDomenica;
    @FXML
    private Spinner<Integer> spAlleMinDomenica;
    @FXML
    private Button newPrenotazioneInserisci;
    @FXML
    private Label avvisiDisplay;
    @FXML
    private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, Void> aulaClm;
    @FXML
    private TableColumn<Prenotazione, Void> docenteClm;
    @FXML
    private TableColumn<Prenotazione, Void> attivitaClm;
    @FXML
    private TableColumn<Prenotazione, Void> azioniClm;
    @FXML
    private VBox boxFasciaOrariaSingola;
    @FXML
    private TableColumn<?, ?> dataInizioClm;
    @FXML
    private TableColumn<?, ?> dataFineClm;
    
    private PrenotazioneModel model;
    @FXML
    private Button resetSearchButton;
    @FXML
    private Button cercaButton;
    @FXML
    private TextField filterAulaSearch;
    @FXML
    private Spinner<?> filterOraInizioOre;
    @FXML
    private Spinner<?> filterOraInizioMin;
    @FXML
    private Spinner<?> filterOraFineOre;
    @FXML
    private Spinner<?> filterOraFineMin;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraSpinners();
        configuraBindingInserisci();
    }

    /**
     * @brief Abilita "Inserisci Prenotazione" solo quando i dati sono completi e coerenti.
     *        Termine ricorrenza e giorni contano solo se la ricorrenza è "Sì".
     */
    private void configuraBindingInserisci() {
        // almeno un giorno scelto nel menu della ricorrenza
        RadioButton[] giorni = { rbLunedi, rbMartedi, rbMercoledi, rbGiovedi, rbVenerdi, rbSabato, rbDomenica };
        Observable[] selezioni = new Observable[giorni.length];
        for (int i = 0; i < giorni.length; i++) {
            selezioni[i] = giorni[i].selectedProperty();
        }
        BooleanBinding nessunGiorno = Bindings.createBooleanBinding(() -> {
            for (RadioButton rb : giorni) {
                if (rb.isSelected()) {
                    return false;
                }
            }
            return true;
        }, selezioni);

        // l'ora di inizio deve precedere quella di fine
        BooleanBinding orarioNonValido = Bindings.createBooleanBinding(() -> {
                    LocalTime inizio = LocalTime.of(newPrenotazioneOraInizioOre.getValue(), newPrenotazioneOraInizioMin.getValue());
                    LocalTime fine = LocalTime.of(newPrenotazioneOraFineOre.getValue(), newPrenotazioneOraFineMin.getValue());
                    return !inizio.isBefore(fine);
                },
                newPrenotazioneOraInizioOre.valueProperty(), newPrenotazioneOraInizioMin.valueProperty(),
                newPrenotazioneOraFineOre.valueProperty(), newPrenotazioneOraFineMin.valueProperty());

        // termine e giorni sono richiesti solo con ricorrenza "Sì"
        BooleanBinding ricorrenzaIncompleta = newPrenotazioneSiRicorrenza.selectedProperty()
                .and(newPrenotazioneTermineRicorrenza.valueProperty().isNull().or(nessunGiorno));
        
        boxFasciaOrariaSingola.disableProperty().bind(newPrenotazioneSiRicorrenza.selectedProperty());

        newPrenotazioneInserisci.disableProperty().bind(
                newPrenotazioneScegliAula.valueProperty().isNull()
                .or(newPrenotazioneScegliDocente.valueProperty().isNull())
                .or(newPrenotazioneScegliAttivita.valueProperty().isNull())
                .or(newPrenotazioneDenominazioneAttivita.textProperty().isEmpty())
                .or(newPrenotazioneData.valueProperty().isNull())
                .or(orarioNonValido)
                .or(ricorrenzaIncompleta));
        
        BooleanBinding datiBaseIncompleti = newPrenotazioneScegliDocente.valueProperty().isNull()
        .or(newPrenotazioneScegliAttivita.valueProperty().isNull())
        .or(newPrenotazioneDenominazioneAttivita.textProperty().isEmpty())
        .or(newPrenotazioneData.valueProperty().isNull())
        .or(orarioNonValido);
        
        // con ricorrenza "No" menu giorni e termine sono disattivati
        giornoRicorrenzaSelector.disableProperty().bind(newPrenotazioneSiRicorrenza.selectedProperty().not());
        newPrenotazioneScegliAula.disableProperty().bind(datiBaseIncompleti.or(ricorrenzaIncompleta));
        
        
    }
    
    private void initTabella(){
        dataInizioClm.setCellValueFactory(new PropertyValueFactory<>("DataOraInizio"));
        dataFineClm.setCellValueFactory(new PropertyValueFactory<>("DataOraFine"));
        aulaClm.setCellValueFactory(new PropertyValueFactory<>("Aula"));
        docenteClm.setCellValueFactory(new PropertyValueFactory<>("docente"));
        attivitaClm.setCellValueFactory(new PropertyValueFactory<>("tipoAttivita"));
        azioniClm.setCellFactory(col -> new TableCell<Prenotazione, Void>() {
            private final Button modificaBtn = new Button("Modifica");
            private final Button eliminaBtn = new Button("Elimina");
            private final HBox box = new HBox(8, modificaBtn, eliminaBtn);

            {   // inizializzatore: eseguito una volta per cella
                box.setAlignment(Pos.CENTER);
                //modificaBtn.setOnAction(e -> apriDialogModifica(getTableView().getItems().get(getIndex())));
                eliminaBtn.setOnAction(e -> {
                    /// Ottiene la prenotazione selezionata
                    Prenotazione p = getTableView().getItems().get(getIndex());
                    /// Finestra di conferma
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());   // la finestra resta legata a quella principale
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare la prenotazione selezionata?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    conferma.showAndWait().ifPresent(risposta -> {
                        if (risposta == elimina) {
                            try {
                                model.rimuovi(p);
                            } catch (DatabaseException ex) {
                                AlertHelper.mostra("Prenotazione non eliminabile", "Prenotazione non eliminabile", ex.getMessage());
                            }
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        
    }
    
    private void apriDialogModifica(){
        throw new UnsupportedOperationException("Da implementare");
    }
    
    public void initModel(PrenotazioneModel model, AulaModel aulaModel, DocenteModel docenteModel) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.aulaModel=aulaModel;
        this.docenteModel=docenteModel;
        tabellaPrenotazioni.setItems(model.getLista());
    }
    
    private void configuraSpinners() {
        for (java.lang.reflect.Field f : getClass().getDeclaredFields()) {
            if (!Spinner.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Spinner<?> s = (Spinner<?>) f.get(this);
                if (s == null || s.getValueFactory() == null) continue;

                s.getValueFactory().setWrapAround(true);
                int max = f.getName().contains("Ore") ? 23 : 59;

                s.getEditor().setTextFormatter(new TextFormatter<>(c -> {
                    String t = c.getControlNewText();
                    return t.isEmpty() || (t.matches("\\d{1,2}") && Integer.parseInt(t) <= max) ? c : null;
                }));

                s.focusedProperty().addListener((obs, oldVal, focused) -> {
                    if (!focused && s.getEditor().getText().isEmpty()) {
                        s.getEditor().setText(String.valueOf(s.getValue()));
                    }
                });
            } catch (IllegalAccessException ignored) {}
        }
    }
    
}