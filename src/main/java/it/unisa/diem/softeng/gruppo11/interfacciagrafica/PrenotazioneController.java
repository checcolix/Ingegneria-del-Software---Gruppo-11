/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.util.*;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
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

/**
 *
 * @author sebastiano
 */
public class PrenotazioneController implements Initializable{

    @FXML
    private DatePicker cercaDataDisponibili;
    @FXML
    private Label cercaOraInizioLabel;
    @FXML
    private Spinner<?> cercaOraInizioDisponibileOre;
    @FXML
    private Spinner<?> cercaOraInizioDisponibileMin;
    @FXML
    private Label cercaOraFineLabel;
    @FXML
    private Spinner<?> cercaOraFineDisponibileOre;
    @FXML
    private Spinner<?> cercaOraFineDisponibileMin;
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
    private ComboBox<?> newPrenotazioneOraInizio;
    @FXML
    private ComboBox<?> newPrenotazioneOraFine;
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
    private RadioButton rbLunedi;
    @FXML
    private Spinner<?> spDalleOreLunedi;
    @FXML
    private Spinner<?> spDalleMinLunedi;
    @FXML
    private Spinner<?> spAlleOreLunedi;
    @FXML
    private Spinner<?> spAlleMinLunedi;
    @FXML
    private RadioButton rbMartedi;
    @FXML
    private Spinner<?> spDalleOreMartedi;
    @FXML
    private Spinner<?> spDalleMinMartedi;
    @FXML
    private Spinner<?> spAlleOreMartedi;
    @FXML
    private Spinner<?> spAlleMinMartedi;
    @FXML
    private RadioButton rbMercoledi;
    @FXML
    private Spinner<?> spDalleOreMercoledi;
    @FXML
    private Spinner<?> spDalleMinMercoledi;
    @FXML
    private Spinner<?> spAlleOreMercoledi;
    @FXML
    private Spinner<?> spAlleMinMercoledi;
    @FXML
    private RadioButton rbGiovedi;
    @FXML
    private Spinner<?> spDalleOreGiovedi;
    @FXML
    private Spinner<?> spDalleMinGiovedi;
    @FXML
    private Spinner<?> spAlleOreGiovedi;
    @FXML
    private Spinner<?> spAlleMinGiovedi;
    @FXML
    private RadioButton rbVenerdi;
    @FXML
    private Spinner<?> spDalleOreVenerdi;
    @FXML
    private Spinner<?> spDalleMinVenerdi;
    @FXML
    private Spinner<?> spAlleOreVenerdi;
    @FXML
    private Spinner<?> spAlleMinVenerdi;
    @FXML
    private RadioButton rbSabato;
    @FXML
    private Spinner<?> spDalleOreSabato;
    @FXML
    private Spinner<?> spDalleMinSabato;
    @FXML
    private Spinner<?> spAlleOreSabato;
    @FXML
    private Spinner<?> spAlleMinSabato;
    @FXML
    private RadioButton rbDomenica;
    @FXML
    private Spinner<?> spDalleOreDomenica;
    @FXML
    private Spinner<?> spDalleMinDomenica;
    @FXML
    private Spinner<?> spAlleOreDomenica;
    @FXML
    private Spinner<?> spAlleMinDomenica;
    @FXML
    private Button newPrenotazioneInserisci;
    @FXML
    private Label avvisiDisplay;
    @FXML
    private TableView<?> tabellaPrenotazioni;
    @FXML
    private TableColumn<?, ?> dataOraClm;
    @FXML
    private TableColumn<?, ?> aulaClm;
    @FXML
    private TableColumn<?, ?> docenteClm;
    @FXML
    private TableColumn<?, ?> attivitaClm;
    @FXML
    private TableColumn<?, ?> azioniClm;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraSpinners();
        
    }
    private void configuraSpinners() {
        for (java.lang.reflect.Field f : getClass().getDeclaredFields()) {
            if (!Spinner.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Spinner<?> s = (Spinner<?>) f.get(this);
                if (s == null || s.getValueFactory() == null) continue;

                s.getValueFactory().setWrapAround(true);
                int max = f.getName().contains("Ore") ? 24 : 59;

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
