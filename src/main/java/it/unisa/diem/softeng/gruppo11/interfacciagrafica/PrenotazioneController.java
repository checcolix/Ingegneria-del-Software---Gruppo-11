/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.Observable;
import javafx.beans.binding.*;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 *
 * @author francesco bonito sebastiano centore
 */
public class PrenotazioneController implements Initializable {
    private PrenotazioneCercaService serviceAttivo;
    private DocenteModel docenteModel;
    private AulaModel aulaModel;
    private PrenotazioneModel model;
    private Operatore operatorePrenotante;
    
    @FXML
    private Button cercaAuleDisponibiliBtn;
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
    private ComboBox<Aula> newPrenotazioneScegliAula;
    @FXML
    private ComboBox<Docente> newPrenotazioneScegliDocente;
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
    private ComboBox<TipoAttivita> newPrenotazioneScegliAttivita;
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
    @FXML private TableColumn<Prenotazione, LocalDateTime> dataInizioClm;
    @FXML private TableColumn<Prenotazione, LocalDateTime> dataFineClm;
    @FXML
    private Button resetSearchButton;
    @FXML
    private Button cercaButton;
    @FXML
    private ComboBox<Aula> filterAulaSearch;
    @FXML
    private Spinner<Integer> filterOraInizioOre;
    @FXML
    private Spinner<Integer> filterOraInizioMin;
    @FXML
    private Spinner<Integer> filterOraFineOre;
    @FXML
    private Spinner<Integer> filterOraFineMin;
    @FXML
    private ComboBox<String> newCorsi;
    @FXML
    private ComboBox<Docente> filterPrenotazioneScegliDocente;
    @FXML
    private TextField filterPrenotazioneDenominazioneAttivita;
    @FXML
    private DatePicker filterDataSelector;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    @FXML
    private Label TermineRicorrenzaLabel;
    @FXML
    private Label RipetizioneLabel;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configuraResetAula();
        configuraSpinners();
        configuraBindingInserisci();
        initTabella();
        configuraDatePickerMinimo(newPrenotazioneData, null);
        configuraDatePickerMinimo(newPrenotazioneTermineRicorrenza, newPrenotazioneData);
        /**
         * mostrano una casella vuota non selezionabile nel ComboBox con dicitura indicata come stringa passata come secondo parametro
         */     
        configuraComboBoxVuoto(newPrenotazioneScegliAula, "Non ci sono aule disponibili");
        configuraComboBoxVuoto(newCorsi, "Il docente non ha corsi");
        
        newPrenotazioneScegliDocente.setOnAction(e -> {
            Docente docente = newPrenotazioneScegliDocente.getValue();
            newCorsi.setValue(null);

            if (docente != null && docente.getCorsiSostenuti() != null && !docente.getCorsiSostenuti().isEmpty()) {
                newCorsi.setItems(FXCollections.observableArrayList(docente.getCorsiSostenuti()));
            } else {
                newCorsi.setItems(FXCollections.observableArrayList(Collections.singletonList(null)));
            }
        });
        cercaButton.setOnAction(e->{
           LocalDate data = filterDataSelector.getValue();

            LocalDateTime dataOraInizioParsed = (data == null) ? null
                    : LocalDateTime.of(data, LocalTime.of(filterOraInizioOre.getValue(), filterOraInizioMin.getValue()));
            LocalDateTime dataOraFineParsed = (data == null) ? null
                    : LocalDateTime.of(data, LocalTime.of(filterOraFineOre.getValue(), filterOraFineMin.getValue()));

            String codiceAula = (filterAulaSearch.getValue() != null)
                    ? filterAulaSearch.getValue().getCodice() : null;
            String emailDocente = (filterPrenotazioneScegliDocente.getValue() != null)
                    ? filterPrenotazioneScegliDocente.getValue().getEmail() : null;
            String denominazione = filterPrenotazioneDenominazioneAttivita.getText().trim();

            lanciaCercaService(
            codiceAula,
            emailDocente,
            denominazione.isEmpty() ? null : denominazione,
            null,                                              
            dataOraInizioParsed,
            dataOraFineParsed,
            model, docenteModel, aulaModel,
            null);
        });
        
        cercaAuleDisponibiliBtn.setOnAction(e->{
            List<Aula> auleLibere = null;
            LocalDate data = cercaDataDisponibili.getValue();
            LocalDateTime dataInizio = LocalDateTime.of(data, LocalTime.of(cercaOraInizioDisponibileOre.getValue(),cercaOraInizioDisponibileMin.getValue()));
            LocalDateTime dataFine = LocalDateTime.of(data, LocalTime.of(cercaOraFineDisponibileOre.getValue(),cercaOraFineDisponibileMin.getValue()));
            List<LocalDateTime[]> intervallo = new ArrayList();
            intervallo.add(new LocalDateTime[]{dataInizio,dataFine});
            try {
                auleLibere = model.getElenco().getAuleLibere(intervallo);
            } catch (DatabaseException ex) {
                Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
            }
            
            TableView<Aula> tabellaAule = new TableView<>();
            tabellaAule.setItems(FXCollections.observableArrayList(auleLibere));
            tabellaAule.setPlaceholder(new Label("Nessuna aula disponibile"));

            TableColumn<Aula, String> nomeClm = new TableColumn<>("Nome");
            nomeClm.setCellValueFactory(new PropertyValueFactory<>("nome"));
            TableColumn<Aula, String> codiceClm = new TableColumn<>("Codice");
            codiceClm.setCellValueFactory(new PropertyValueFactory<>("codice"));
            TableColumn<Aula, String> edificioClm = new TableColumn<>("Edificio");
            edificioClm.setCellValueFactory(new PropertyValueFactory<>("edificio"));
            TableColumn<Aula, Integer> pianoClm = new TableColumn<>("Piano");
            pianoClm.setCellValueFactory(new PropertyValueFactory<>("piano"));
            TableColumn<Aula, Integer> capienzaClm = new TableColumn<>("Capienza");
            capienzaClm.setCellValueFactory(new PropertyValueFactory<>("capienza"));
            TableColumn<Aula, String> elettrificataClm = new TableColumn<>("Elettrificata");
            elettrificataClm.setCellValueFactory(r ->
                    new javafx.beans.property.SimpleStringProperty(r.getValue().isElettrificata() ? "Sì" : "No"));

            tabellaAule.getColumns().addAll(nomeClm, codiceClm, edificioClm, pianoClm, capienzaClm, elettrificataClm);
            tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            HBox hb = new HBox(tabellaAule);
            HBox.setHgrow(tabellaAule, Priority.ALWAYS);
            hb.setPrefSize(600, 300);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.initOwner(cercaAuleDisponibiliBtn.getScene().getWindow());
            dialog.setTitle("Aule disponibili");
            dialog.setHeaderText("Aule libere il " + data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + " dalle " + dataInizio.toLocalTime() + " alle " + dataFine.toLocalTime());
            dialog.getDialogPane().setContent(hb);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();
        });
        
        newPrenotazioneInserisci.setOnAction(e -> {
            Aula aula = newPrenotazioneScegliAula.getValue();
            Docente docente = newPrenotazioneScegliDocente.getValue();
            TipoAttivita attivita = newPrenotazioneScegliAttivita.getValue();
            String denominazioneAttivita = null;
            if (newPrenotazioneScegliCorsi.isSelected()) denominazioneAttivita = newCorsi.getValue();
            if (newPrenotazioneTestoLibero.isSelected()) denominazioneAttivita = newPrenotazioneDenominazioneAttivita.getText();
            LocalDate data = newPrenotazioneData.getValue();
            LocalDateTime dataInizio = LocalDateTime.of(data,
                    LocalTime.of(newPrenotazioneOraInizioOre.getValue(), newPrenotazioneOraInizioMin.getValue()));
            LocalDateTime dataFine = LocalDateTime.of(data,
                    LocalTime.of(newPrenotazioneOraFineOre.getValue(), newPrenotazioneOraFineMin.getValue()));

            boolean ricorrenza = newPrenotazioneSiRicorrenza.isSelected();
            LocalDate dataFineRicorrenza = newPrenotazioneTermineRicorrenza.getValue();

            boolean inserimentoRiuscito = false; // Flag per resettare solo se non ci sono errori DB

            if (ricorrenza) {
                Map<DayOfWeek, List<LocalTime>> orariRicorrenzaMap = new HashMap<>();
                List<RadioButton> rbList = Arrays.asList(rbLunedi, rbMartedi, rbMercoledi, rbGiovedi, rbVenerdi, rbSabato, rbDomenica);
                List<Spinner<Integer>> dalleOre = Arrays.asList(spDalleOreLunedi, spDalleOreMartedi, spDalleOreMercoledi, spDalleOreGiovedi, spDalleOreVenerdi, spDalleOreSabato, spDalleOreDomenica);
                List<Spinner<Integer>> dalleMin = Arrays.asList(spDalleMinLunedi, spDalleMinMartedi, spDalleMinMercoledi, spDalleMinGiovedi, spDalleMinVenerdi, spDalleMinSabato, spDalleMinDomenica);
                List<Spinner<Integer>> alleOre = Arrays.asList(spAlleOreLunedi, spAlleOreMartedi, spAlleOreMercoledi, spAlleOreGiovedi, spAlleOreVenerdi, spAlleOreSabato, spAlleOreDomenica);
                List<Spinner<Integer>> alleMin = Arrays.asList(spAlleMinLunedi, spAlleMinMartedi, spAlleMinMercoledi, spAlleMinGiovedi, spAlleMinVenerdi, spAlleMinSabato, spAlleMinDomenica);

                for (int i = 0; i < 7; i++) {
                    if (rbList.get(i).isSelected()) {
                        orariRicorrenzaMap.put(DayOfWeek.of(i + 1), Arrays.asList(
                                LocalTime.of(dalleOre.get(i).getValue(), dalleMin.get(i).getValue()),
                                LocalTime.of(alleOre.get(i).getValue(), alleMin.get(i).getValue())));
                    }
                }

                String idRicorrenza = UUID.randomUUID().toString();
                try {
                    for (Map.Entry<DayOfWeek, List<LocalTime>> en : orariRicorrenzaMap.entrySet()) {
                        LocalTime oraInizio = en.getValue().get(0);
                        LocalTime oraFine = en.getValue().get(1);
                        LocalDate corrente = data.with(TemporalAdjusters.nextOrSame(en.getKey()));

                        while (!corrente.isAfter(dataFineRicorrenza)) {
                            Prenotazione p = new Prenotazione(UUID.randomUUID().toString(), aula, docente, attivita, denominazioneAttivita, LocalDateTime.of(corrente, oraInizio), LocalDateTime.of(corrente, oraFine), operatorePrenotante.getTokenAccount(), idRicorrenza);
                            model.aggiungi(p);
                            corrente = corrente.plusWeeks(1);
                        }
                    }
                    inserimentoRiuscito = true;
                } catch (DatabaseException ex) {
                    Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
                }
            } else {
                try {
                    model.aggiungi(new Prenotazione(UUID.randomUUID().toString(), aula, docente, attivita, denominazioneAttivita, dataInizio, dataFine, operatorePrenotante.getTokenAccount(), null));
                    inserimentoRiuscito = true;
                } catch (DatabaseException ex) {
                    Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
                }
            }

            // Reset dei campi solo se l'operazione sul DB è andata a buon fine
            if (inserimentoRiuscito) {
                resetCampiPrenotazione();
            }
        });
        
        //DA VEDERE PER LE OSSERVABLE LIST
        newPrenotazioneScegliAula.setOnShowing(e -> {
            LocalDate dataInizio = newPrenotazioneData.getValue();
            LocalDate dataFine = newPrenotazioneTermineRicorrenza.isDisable() ? null : newPrenotazioneTermineRicorrenza.getValue();
            List<LocalDateTime[]> intervalli = calcolaIntervalliPrenotazione(dataInizio, dataFine);
            try {
                List<Aula> libereRicorrenza = model.getElenco().getAuleLibere(intervalli);
                if (libereRicorrenza.isEmpty()) {
                    newPrenotazioneScegliAula.setItems(FXCollections.observableArrayList(Collections.singletonList(null)));
                } else {
                    newPrenotazioneScegliAula.setItems(FXCollections.observableArrayList(libereRicorrenza));
                }
            } catch (DatabaseException ex) {
                Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
            
    }
    
    
    /**
    * @brief Crea una cella di tabella che mostra una data e ora in formato leggibile.
    *
    * La cella riceve un valore LocalDateTime e lo visualizza come testo secondo
    * il formato FORMATO (ad esempio "10/12/2026 09:30"), senza la "T" che separa
    * data e ora nella rappresentazione ISO-8601. Il valore sottostante resta un
    * LocalDateTime, quindi l'ordinamento della colonna rimane cronologico.
    *
    * @pre  FORMATO è un DateTimeFormatter non null.
    * @post La cella restituita mostra la data formattata, oppure nessun testo
    *       se la riga è vuota o il valore è null.
    * @return una nuova TableCell<Prenotazione, LocalDateTime> da assegnare alla
    *         colonna tramite setCellFactory.
    */
    private TableCell<Prenotazione, LocalDateTime> cellaData() {
        return new TableCell<Prenotazione, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime data, boolean empty) {
                super.updateItem(data, empty);
                setText(empty || data == null ? null : data.format(FORMATO));
            }
        };
    }
    
    
    /**
     * Restituisce la lista di intervalli [inizio, fine] sia per prenotazione singola che ricorrente.
     * Utile sia quando clicchi su Inserisci, sia quando apri la ComboBox delle aule disponibili.
     */
    private List<LocalDateTime[]> calcolaIntervalliPrenotazione(LocalDate dataInizio, LocalDate dataFine) {
        List<LocalDateTime[]> intervalli = new ArrayList<>();

        if (NewPrenotazioneNoRicorrenza.isSelected()) {
            LocalTime inizio = LocalTime.of(
                    newPrenotazioneOraInizioOre.getValue(),
                    newPrenotazioneOraInizioMin.getValue()
            );
            LocalTime fine = LocalTime.of(
                    newPrenotazioneOraFineOre.getValue(),
                    newPrenotazioneOraFineMin.getValue()
            );

            intervalli.add(new LocalDateTime[]{
                LocalDateTime.of(dataInizio, inizio),
                LocalDateTime.of(dataInizio, fine)
            });
        } else {
            Map<DayOfWeek, LocalTime[]> orariPerGiorno = raccogliOrariRicorrenza();
            intervalli = generaIntervalliRicorrenti(dataInizio, dataFine, 1, orariPerGiorno);
        }

        return intervalli;
    }

    /**
     * Raccoglie dalla UI i giorni selezionati nel MenuButton e le relative fasce orarie.
     */
    private Map<DayOfWeek, LocalTime[]> raccogliOrariRicorrenza() {
        Map<DayOfWeek, LocalTime[]> mappa = new EnumMap<>(DayOfWeek.class);

        aggiungiSeSelezionato(mappa, DayOfWeek.MONDAY, rbLunedi, spDalleOreLunedi, spDalleMinLunedi, spAlleOreLunedi, spAlleMinLunedi);
        aggiungiSeSelezionato(mappa, DayOfWeek.TUESDAY, rbMartedi, spDalleOreMartedi, spDalleMinMartedi, spAlleOreMartedi, spAlleMinMartedi);
        aggiungiSeSelezionato(mappa, DayOfWeek.WEDNESDAY, rbMercoledi, spDalleOreMercoledi, spDalleMinMercoledi, spAlleOreMercoledi, spAlleMinMercoledi);
        aggiungiSeSelezionato(mappa, DayOfWeek.THURSDAY, rbGiovedi, spDalleOreGiovedi, spDalleMinGiovedi, spAlleOreGiovedi, spAlleMinGiovedi);
        aggiungiSeSelezionato(mappa, DayOfWeek.FRIDAY, rbVenerdi, spDalleOreVenerdi, spDalleMinVenerdi, spAlleOreVenerdi, spAlleMinVenerdi);
        aggiungiSeSelezionato(mappa, DayOfWeek.SATURDAY, rbSabato, spDalleOreSabato, spDalleMinSabato, spAlleOreSabato, spAlleMinSabato);
        aggiungiSeSelezionato(mappa, DayOfWeek.SUNDAY, rbDomenica, spDalleOreDomenica, spDalleMinDomenica, spAlleOreDomenica, spAlleMinDomenica);

        return mappa;
    }

    private void aggiungiSeSelezionato(Map<DayOfWeek, LocalTime[]> mappa,DayOfWeek giorno,RadioButton rb,Spinner<Integer> dalleOre,Spinner<Integer> dalleMin, Spinner<Integer> alleOre,Spinner<Integer> alleMin) {
        if (rb.isSelected()) {
            LocalTime inizio = LocalTime.of(dalleOre.getValue(), dalleMin.getValue());
            LocalTime fine = LocalTime.of(alleOre.getValue(), alleMin.getValue());
            mappa.put(giorno, new LocalTime[]{inizio, fine});
        }
    }

    public static List<LocalDateTime[]> generaIntervalliRicorrenti(LocalDate dataInizio,LocalDate dataFine,int passoSettimane,Map<DayOfWeek, LocalTime[]> orariPerGiorno) {

        List<LocalDateTime[]> intervalli = new ArrayList<>();

        // Scorre ogni giorno selezionato (es. MONDAY -> [09:00, 11:00])
        for (Map.Entry<DayOfWeek, LocalTime[]> entry : orariPerGiorno.entrySet()) {
            DayOfWeek giorno = entry.getKey();
            LocalTime oraInizio = entry.getValue()[0];
            LocalTime oraFine = entry.getValue()[1];

            // Trova la prima occorrenza valida di quel giorno a partire da dataInizio
            LocalDate corrente = dataInizio.with(TemporalAdjusters.nextOrSame(giorno));

            // Genera tutte le occorrenze fino a dataFine saltando di 'passoSettimane' settimane
            while (!corrente.isAfter(dataFine)) {
                intervalli.add(new LocalDateTime[]{
                    LocalDateTime.of(corrente, oraInizio),
                    LocalDateTime.of(corrente, oraFine)
                });
                corrente = corrente.plusWeeks(passoSettimane);
            }
        }

        return intervalli;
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
        
        newCorsi.disableProperty().bind(newPrenotazioneTestoLibero.selectedProperty());
        
        newPrenotazioneTermineRicorrenza.disableProperty().bind(NewPrenotazioneNoRicorrenza.selectedProperty());
        
        newPrenotazioneScegliCorsi.disableProperty().bind(newPrenotazioneScegliDocente.valueProperty().isNull());
        
        newPrenotazioneDenominazioneAttivita.disableProperty().bind(newPrenotazioneScegliCorsi.selectedProperty());
        
        BooleanBinding denominazioneMancante = Bindings.when(newPrenotazioneScegliCorsi.selectedProperty())
                .then(newCorsi.valueProperty().isNull())
                .otherwise(newPrenotazioneDenominazioneAttivita.textProperty().isEmpty());
        
        newPrenotazioneInserisci.disableProperty().bind(
                newPrenotazioneScegliAula.valueProperty().isNull()
                .or(newPrenotazioneScegliDocente.valueProperty().isNull())
                .or(newPrenotazioneScegliAttivita.valueProperty().isNull())
                .or(denominazioneMancante)
                .or(newPrenotazioneData.valueProperty().isNull())
                .or(orarioNonValido)
                .or(ricorrenzaIncompleta));
        
        BooleanBinding datiBaseIncompleti = newPrenotazioneScegliDocente.valueProperty().isNull()
                .or(newPrenotazioneScegliAttivita.valueProperty().isNull())
                .or(denominazioneMancante)
                .or(newPrenotazioneData.valueProperty().isNull())
                .or(orarioNonValido);

        // con ricorrenza "No" menu giorni e termine sono disattivati
        giornoRicorrenzaSelector.disableProperty().bind(newPrenotazioneSiRicorrenza.selectedProperty().not());
        newPrenotazioneScegliAula.disableProperty().bind(datiBaseIncompleti.or(ricorrenzaIncompleta));
        
        BooleanProperty isRicorrente = newPrenotazioneSiRicorrenza.selectedProperty();

        RipetizioneLabel.visibleProperty().bind(isRicorrente);
        RipetizioneLabel.managedProperty().bind(isRicorrente);

        giornoRicorrenzaSelector.visibleProperty().bind(isRicorrente);
        giornoRicorrenzaSelector.managedProperty().bind(isRicorrente);

        newPrenotazioneTermineRicorrenza.visibleProperty().bind(isRicorrente);
        newPrenotazioneTermineRicorrenza.managedProperty().bind(isRicorrente);

        TermineRicorrenzaLabel.visibleProperty().bind(isRicorrente);
        TermineRicorrenzaLabel.managedProperty().bind(isRicorrente);
    }

    private void initTabella() {
        dataInizioClm.setCellValueFactory(new PropertyValueFactory<>("DataOraInizio"));
        dataFineClm.setCellValueFactory(new PropertyValueFactory<>("DataOraFine"));
        dataInizioClm.setCellFactory(col -> cellaData());
        dataFineClm.setCellFactory(col -> cellaData());
        aulaClm.setCellValueFactory(new PropertyValueFactory<>("Aula"));
        docenteClm.setCellValueFactory(new PropertyValueFactory<>("docente"));
        attivitaClm.setCellValueFactory(new PropertyValueFactory<>("tipoAttivita"));
        
        azioniClm.setCellFactory(col -> new TableCell<Prenotazione, Void>() {
            private final Button modificaBtn = new Button("Modifica");
            private final Button eliminaBtn = new Button("Elimina");
            private final Button infoBtn = new Button("ⓘ");
            private final HBox box = new HBox(8, infoBtn, modificaBtn, eliminaBtn);

            {
                box.setAlignment(Pos.CENTER);
                modificaBtn.setOnAction(e -> {
                    Prenotazione p = getTableView().getItems().get(getIndex());
                    apriDialogModifica(p);
                });
                eliminaBtn.setOnAction(e -> {
                    Prenotazione p = getTableView().getItems().get(getIndex());
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare la prenotazione selezionata?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    ButtonType eliminaRicorrente = new ButtonType("Elimina tutta la ricorrenza", ButtonBar.ButtonData.OK_DONE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    DatePicker dpInizio = new DatePicker();
                    DatePicker dpFine = new DatePicker();

                    if (p.getIdRicorrenza() != null) {
                        dpInizio.setPromptText("Opzionale");
                        dpFine.setPromptText("Opzionale");
                        dpInizio.setPrefWidth(135);
                        dpFine.setPrefWidth(135);
                        configuraDatePickerMinimo(dpInizio, null);
                        configuraDatePickerMinimo(dpFine, dpInizio);
                        conferma.getButtonTypes().add(eliminaRicorrente);

                        // Azzera la data di fine se l'utente sposta l'inizio oltre la fine già scelta
                        dpInizio.setOnAction(ev -> {
                            if (dpInizio.getValue() != null && dpFine.getValue() != null
                                    && dpFine.getValue().isBefore(dpInizio.getValue())) {
                                dpFine.setValue(null);
                            }
                        });

                        // Tasto per azzerare le date selezionate, attivo solo se almeno una data è impostata
                        Button resetDateBtn = new Button("Reset");
                        resetDateBtn.disableProperty().bind(dpInizio.valueProperty().isNull().and(dpFine.valueProperty().isNull()));
                        resetDateBtn.setOnAction(ev -> {
                            dpInizio.setValue(null);
                            dpFine.setValue(null);
                        });

                        // Recupera il nodo grafico del ButtonType e impedisce al layout di troncarne il testo
                        Button btnRic = (Button) conferma.getDialogPane().lookupButton(eliminaRicorrente);
                        btnRic.setMinWidth(Region.USE_PREF_SIZE);
                        btnRic.textProperty().bind(Bindings.when(dpInizio.valueProperty().isNotNull().or(dpFine.valueProperty().isNotNull()))
                                .then("Elimina ricorrenza nell'intervallo")
                                .otherwise("Elimina tutta la ricorrenza"));

                        HBox rigaDate = new HBox(10, new Label("Dal:"), dpInizio, new Label("Al:"), dpFine, resetDateBtn);
                        rigaDate.setAlignment(Pos.CENTER_LEFT);

                        conferma.getDialogPane().setContent(new VBox(10,
                                new Label("L'operazione non può essere annullata.\nSeleziona un intervallo per eliminare solo parte della ricorrenza:"),
                                rigaDate));
                        conferma.getDialogPane().setMinWidth(560); // Allarga la finestra per ospitare comodamente i 3 pulsanti
                    }

                    conferma.showAndWait().ifPresent(risposta -> {
                        try {
                            if (risposta == elimina) {
                                model.rimuovi(p);
                            } else if (risposta == eliminaRicorrente) {
                                // Copia la lista per evitare ConcurrentModificationException durante model.rimuovi(x)
                                for (Prenotazione x : new ArrayList<>(model.getElenco().getElementi())) {
                                    LocalDate data = x.getDataOraInizio().toLocalDate();
                                    boolean inIntervallo = (dpInizio.getValue() == null || !data.isBefore(dpInizio.getValue()))
                                                        && (dpFine.getValue() == null || !data.isAfter(dpFine.getValue()));

                                    if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza()) && inIntervallo) {
                                        model.rimuovi(x);
                                    }
                                }
                            }
                        } catch (DatabaseException ex) {
                            AlertHelper.mostra("Prenotazione non eliminabile", "Prenotazione non eliminabile", ex.getMessage());
                        }
                    });
                });

                infoBtn.setTooltip(new Tooltip("Mostra i dettagli della prenotazione"));
                infoBtn.setOnAction(e -> {
                    Prenotazione p = getTableView().getItems().get(getIndex());

                    String docente = p.getDocente() == null ? "-"
                            : p.getDocente().getNome() + " " + p.getDocente().getCognome()
                              + " (" + p.getDocente().getEmail() + ")";
                    String ricorrenza = p.getIdRicorrenza() == null ? "Prenotazione singola" : "Fa parte di una ricorrenza";
                    String operatore = operatorePrenotante == null ? "-" : operatorePrenotante.toString();

                    AlertHelper.mostra(Alert.AlertType.INFORMATION, "Informazioni Prenotazione",
                            p.getDenominazioneAttivita(),
                            "Aula: " + p.getAula()
                            + "\nDocente: " + docente
                            + "\nTipo attività: " + p.getTipoAttivita()
                            + "\nInizio: " + p.getDataOraInizio().format(FORMATO)
                            + "\nFine: " + p.getDataOraFine().format(FORMATO)
                            + "\nRicorrenza: " + ricorrenza
                            + "\nOperatore prenotante:\n" + operatore);
                });
                
                
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void apriDialogModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    public void initModel(PrenotazioneModel model, AulaModel aulaModel, DocenteModel docenteModel, Operatore operatore) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.aulaModel = aulaModel;
        this.docenteModel = docenteModel;
        this.operatorePrenotante=operatore;
        tabellaPrenotazioni.setItems(model.getLista());
        filterAulaSearch.setItems(aulaModel.getLista());
        if (docenteModel.getLista().isEmpty()) {
            new DocenteCercaService(docenteModel, "", "", "").start();
        }
        filterPrenotazioneScegliDocente.setItems(docenteModel.getLista());
        newPrenotazioneScegliDocente.setItems(docenteModel.getLista());
        newPrenotazioneScegliAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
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

    public void lanciaCercaService(String aulaCodice, String docenteMail, String tipoAttivita, String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, PrenotazioneModel model, DocenteModel docenteModel, AulaModel aulaModel, String idRicorrenza ) {
        /** Interrompe l'eventuale ricerca precedente ancora 
             * in corso per evitare sovrapposizioni e duplicati nella tabella
        */
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new PrenotazioneCercaService(aulaCodice,docenteMail,tipoAttivita,denominazione,dataOraInizio,dataOraFine,model,docenteModel,aulaModel,idRicorrenza);
        serviceAttivo.setOnFailed(e -> {
            Throwable errore = serviceAttivo.getException();
            if (errore != null) {
                errore.printStackTrace();
            }
        });
        serviceAttivo.start();
        ///mentre il thread scarica, mostro lo stato sullo schermo in basso usando il costrutto when
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
        
        
    resetSearchButton.setOnAction(e->{       
        if (serviceAttivo != null) serviceAttivo.cancel();
            filterAulaSearch.setValue(null);
            filterPrenotazioneDenominazioneAttivita.clear();
            filterPrenotazioneScegliDocente.setValue(null);
            filterDataSelector.setValue(null);
            filterOraInizioOre.getValueFactory().setValue(8);
            filterOraInizioMin.getValueFactory().setValue(0);
            filterOraFineOre.getValueFactory().setValue(18);
            filterOraFineMin.getValueFactory().setValue(0);
            model.getLista().clear();    
    });
    
    cercaButton.textProperty().bind(Bindings
        .when(filterAulaSearch.valueProperty().isNull()
                .and(filterPrenotazioneScegliDocente.valueProperty().isNull())
                .and(filterPrenotazioneDenominazioneAttivita.textProperty().isEmpty())
                .and(filterDataSelector.valueProperty().isNull()))
        .then("Scarica elenco completo")
        .otherwise("Cerca"));
    
    
        
    }
    private void resetCampiPrenotazione() {
        
        newPrenotazioneScegliAula.getSelectionModel().clearSelection(); 
        newPrenotazioneScegliDocente.getSelectionModel().clearSelection();
        newPrenotazioneScegliAttivita.getSelectionModel().clearSelection();
        newCorsi.getSelectionModel().clearSelection();

       
        newPrenotazioneDenominazioneAttivita.clear();
        newPrenotazioneData.setValue(LocalDate.now()); 
        newPrenotazioneTermineRicorrenza.setValue(null);

        
        newPrenotazioneScegliCorsi.setSelected(false); 
        newPrenotazioneTestoLibero.setSelected(false);
        newPrenotazioneSiRicorrenza.setSelected(false);
        NewPrenotazioneNoRicorrenza.setSelected(true); 

        
        newPrenotazioneOraInizioOre.getValueFactory().setValue(8);
        newPrenotazioneOraInizioMin.getValueFactory().setValue(0);
        newPrenotazioneOraFineOre.getValueFactory().setValue(9);
        newPrenotazioneOraFineMin.getValueFactory().setValue(0);

       
        List<RadioButton> rbList = Arrays.asList(rbLunedi, rbMartedi, rbMercoledi, rbGiovedi, rbVenerdi, rbSabato, rbDomenica);
        List<Spinner<Integer>> dalleOre = Arrays.asList(spDalleOreLunedi, spDalleOreMartedi, spDalleOreMercoledi, spDalleOreGiovedi, spDalleOreVenerdi, spDalleOreSabato, spDalleOreDomenica);
        List<Spinner<Integer>> dalleMin = Arrays.asList(spDalleMinLunedi, spDalleMinMartedi, spDalleMinMercoledi, spDalleMinGiovedi, spDalleMinVenerdi, spDalleMinSabato, spDalleMinDomenica);
        List<Spinner<Integer>> alleOre = Arrays.asList(spAlleOreLunedi, spAlleOreMartedi, spAlleOreMercoledi, spAlleOreGiovedi, spAlleOreVenerdi, spAlleOreSabato, spAlleOreDomenica);
        List<Spinner<Integer>> alleMin = Arrays.asList(spAlleMinLunedi, spAlleMinMartedi, spAlleMinMercoledi, spAlleMinGiovedi, spAlleMinVenerdi, spAlleMinSabato, spAlleMinDomenica);

        for (int i = 0; i < 7; i++) {
            rbList.get(i).setSelected(false);
            dalleOre.get(i).getValueFactory().setValue(8);
            dalleMin.get(i).getValueFactory().setValue(0);
            alleOre.get(i).getValueFactory().setValue(9);
            alleMin.get(i).getValueFactory().setValue(0);
        }
    }
    private void configuraResetAula() {

        newPrenotazioneData.setOnAction(e -> invalidaSceltaAula());
        newPrenotazioneTermineRicorrenza.setOnAction(e -> invalidaSceltaAula());
        newPrenotazioneSiRicorrenza.setOnAction(e -> invalidaSceltaAula());
        NewPrenotazioneNoRicorrenza.setOnAction(e -> invalidaSceltaAula());

       
        List<Spinner<Integer>> spinnersSingoli = Arrays.asList(
            newPrenotazioneOraInizioOre, newPrenotazioneOraInizioMin,
            newPrenotazioneOraFineOre, newPrenotazioneOraFineMin
        );
        for (Spinner<Integer> sp : spinnersSingoli) {
            sp.setOnMouseClicked(e -> invalidaSceltaAula());
            sp.getEditor().setOnAction(e -> invalidaSceltaAula());
        }

       
        List<RadioButton> rbList = Arrays.asList(rbLunedi, rbMartedi, rbMercoledi, rbGiovedi, rbVenerdi, rbSabato, rbDomenica);
        List<Spinner<Integer>> tuttiSpinnersRicorrenza = Arrays.asList(
            spDalleOreLunedi, spDalleOreMartedi, spDalleOreMercoledi, spDalleOreGiovedi, spDalleOreVenerdi, spDalleOreSabato, spDalleOreDomenica,
            spDalleMinLunedi, spDalleMinMartedi, spDalleMinMercoledi, spDalleMinGiovedi, spDalleMinVenerdi, spDalleMinSabato, spDalleMinDomenica,
            spAlleOreLunedi, spAlleOreMartedi, spAlleOreMercoledi, spAlleOreGiovedi, spAlleOreVenerdi, spAlleOreSabato, spAlleOreDomenica,
            spAlleMinLunedi, spAlleMinMartedi, spAlleMinMercoledi, spAlleMinGiovedi, spAlleMinVenerdi, spAlleMinSabato, spAlleMinDomenica
        );

        for (RadioButton rb : rbList) {
            rb.setOnAction(e -> invalidaSceltaAula());
        }
        for (Spinner<Integer> sp : tuttiSpinnersRicorrenza) {
            sp.setOnMouseClicked(e -> invalidaSceltaAula());
            sp.getEditor().setOnAction(e -> invalidaSceltaAula());
        }
    }

    private void invalidaSceltaAula() {
        if (newPrenotazioneScegliAula.getValue() != null) {
            newPrenotazioneScegliAula.setValue(null);
        }
    }
    
/**
     * @brief Configura un DatePicker disabilitando l'input manuale e bloccando la selezione di date precedenti a una soglia minima.
     *
     * La data minima selezionabile corrisponde al valore contenuto in riferimento,
     * oppure alla data odierna LocalDate.now() nel caso in cui riferimento
     * sia null o non abbia alcuna data selezionata.
     *
     * @param[in] target      il DatePicker da configurare
     * @param[in] riferimento il DatePicker da cui ricavare la data minima consentita;
     *                        può essere null per impostare come soglia la data odierna
     *
     * @pre  target non è null
     * @post target non è modificabile manualmente e disabilita le date precedenti
     *       alla data selezionata in riferimento (o alla data odierna se riferimento è null o vuoto)
     */
    private void configuraDatePickerMinimo(DatePicker target, DatePicker riferimento) {
        target.setEditable(false);
        target.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate soglia = (riferimento != null && riferimento.getValue() != null)
                        ? riferimento.getValue() : LocalDate.now();
                if (date != null && date.isBefore(soglia)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;");
                }
            }
        });
    }
    /**
     * @brief Configura un ComboBox per mostrare una voce disabilitata personalizzata quando contiene un elemento nullo.
     * @param[in] comboBox          il ComboBox da configurare
     * @param[in] messaggioVuoto    il testo da mostrare come voce non selezionabile quando l'elemento è null
     * @post le celle del menu a tendina del comboBox visualizzano messaggioVuoto in stile disabilitato se l'elemento è null,
     *       altrimenti mostrano la rappresentazione testuale dell'elemento selezionabile.
     */
    private <T> void configuraComboBoxVuoto(ComboBox<T> comboBox, String messaggioVuoto) {
        // Definisce come deve essere creata e disegnata ogni singola riga (cella) del menu a tendina del ComboBox
        comboBox.setCellFactory(listView -> new ListCell<T>() {

            // Metodo chiamato automaticamente da JavaFX ogni volta che una riga della lista deve essere aggiornata o ridisegnata
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { //se non ha alcun elemento al proprio interno
                    setText(null);
                    setDisable(false);
                } else if (item == null) { //se il ComboBox contiene un solo elemento nella lista che è null
                    setText(messaggioVuoto);
                    setDisable(true);
                    setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
                } else { // Altrimenti mostra il contenuto normalmente, riabilitando la cella e resettandone lo stile
                    setText(item.toString());
                    setDisable(false);
                    setStyle("");
                }
            }
        });
    }

    /**
    * @brief Apre una finestra di dialogo modale per la modifica di una prenotazione esistente.
    *
    * Mostra un modulo precompilato con i dati della prenotazione passata come parametro
    * (aula, docente, tipo di attività, denominazione, data e fasce orarie), permettendo
    * di salvarne le modifiche solo quando tutti i campi obbligatori sono valorizzati e
    * l'orario di inizio precede quello di fine. Alla conferma verifica la disponibilità
    * di aula e docente e aggiorna la prenotazione nel model e nella tabella.
    *
    * @param[in] p la prenotazione da modificare
    *
    * @pre  p non è null; model, aulaModel, docenteModel, operatorePrenotante e tabellaPrenotazioni sono inizializzati
    * @post Se l'utente conferma con "Salva", i vincoli di disponibilità sono rispettati e non si
    *       verificano errori sul database, la prenotazione viene aggiornata e la tabella viene ricaricata;
    *       altrimenti viene mostrato un avviso e non viene applicata alcuna modifica
    */
    private void apriDialogModifica(Prenotazione p) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tabellaPrenotazioni.getScene().getWindow());
        dialog.setTitle("Modifica prenotazione");
        dialog.setHeaderText("Modifica i dati della prenotazione");

        ButtonType salvaBtn = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType salvaFutureBtn = new ButtonType("Salva per tutte le future", ButtonBar.ButtonData.OK_DONE);
        ButtonType annullaBtn = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(annullaBtn, salvaBtn);
        if (p.getIdRicorrenza() != null) {
            dialog.getDialogPane().getButtonTypes().add(salvaFutureBtn);
            dialog.getDialogPane().setMinWidth(520);
        }

        ComboBox<Docente> cbDocente = new ComboBox<>(docenteModel.getLista());
        cbDocente.setValue(p.getDocente());
        cbDocente.setMaxWidth(Double.MAX_VALUE);

        ComboBox<TipoAttivita> cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        cbTipo.setValue(p.getTipoAttivita());
        cbTipo.setMaxWidth(Double.MAX_VALUE);

        TextField tfDenominazione = new TextField(p.getDenominazioneAttivita());

        ComboBox<Aula> cbAula = new ComboBox<>(FXCollections.observableArrayList(p.getAula()));
        cbAula.setValue(p.getAula());
        cbAula.setMaxWidth(Double.MAX_VALUE);
        configuraComboBoxVuoto(cbAula, "Non ci sono aule disponibili");

        // Carica le aule libere nella fascia oraria fissa della prenotazione
        cbAula.setOnShowing(e -> {
            List<LocalDateTime[]> intervalli = new ArrayList<>();
            if (p.getIdRicorrenza() != null) {
                LocalDateTime adesso = LocalDateTime.now();
                for (Prenotazione x : model.getElenco().getElementi()) {
                    if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza()) && !x.getDataOraInizio().isBefore(adesso)) {
                        intervalli.add(new LocalDateTime[]{x.getDataOraInizio(), x.getDataOraFine()});
                    }
                }
            }
            if (intervalli.isEmpty()) {
                intervalli.add(new LocalDateTime[]{p.getDataOraInizio(), p.getDataOraFine()});
            }

            try {
                List<Aula> libere = new ArrayList<>(model.getElenco().getAuleLibere(intervalli));
                // L'aula attuale è occupata da 'p' stessa, quindi la reinseriamo se presente
                if (p.getAula() != null && !libere.contains(p.getAula())) {
                    libere.add(p.getAula());
                }
                cbAula.setItems(libere.isEmpty()
                        ? FXCollections.observableArrayList(Collections.singletonList(null))
                        : FXCollections.observableArrayList(libere));
            } catch (DatabaseException ex) {
                Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(10, 15, 10, 15));
        grid.addRow(0, new Label("Inizio"), new Label(p.getDataOraInizio().format(FORMATO)));
        grid.addRow(1, new Label("Fine"), new Label(p.getDataOraFine().format(FORMATO)));
        grid.addRow(2, new Label("Docente"), cbDocente);
        grid.addRow(3, new Label("Tipo attività"), cbTipo);
        grid.addRow(4, new Label("Denominazione"), tfDenominazione);
        grid.addRow(5, new Label("Aula"), cbAula);

        BooleanBinding campiNonValidi = cbAula.valueProperty().isNull()
                .or(cbDocente.valueProperty().isNull())
                .or(cbTipo.valueProperty().isNull())
                .or(tfDenominazione.textProperty().isEmpty());

        ((Button) dialog.getDialogPane().lookupButton(salvaBtn)).disableProperty().bind(campiNonValidi);
        if (p.getIdRicorrenza() != null) {
            Button btnFuture = (Button) dialog.getDialogPane().lookupButton(salvaFutureBtn);
            btnFuture.setMinWidth(Region.USE_PREF_SIZE);
            btnFuture.disableProperty().bind(campiNonValidi);
        }

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> risultato = dialog.showAndWait();
        if (risultato.isPresent() && (risultato.get() == salvaBtn || risultato.get() == salvaFutureBtn)) {
            String nuovaDenom = tfDenominazione.getText().trim();
            try {
                if (risultato.get() == salvaBtn) {
                    boolean ok = model.getElenco().modificaPrenotazione(
                            p, cbAula.getValue(), cbDocente.getValue(), cbTipo.getValue(),
                            nuovaDenom, null, null, null);
                    if (!ok) {
                        AlertHelper.mostra(Alert.AlertType.WARNING,
                                "Modifica non consentita",
                                "Docente non disponibile",
                                "Il docente selezionato sta già tenendo un'altra lezione in questa fascia oraria.",
                                3);
                    }
                } else {
                    LocalDateTime adesso = LocalDateTime.now();
                    boolean tutteOk = true;
                    for (Prenotazione x : new ArrayList<>(model.getElenco().getElementi())) {
                        if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza())
                                && !x.getDataOraInizio().isBefore(adesso)) {
                            boolean ok = model.getElenco().modificaPrenotazione(
                                    x, cbAula.getValue(), cbDocente.getValue(), cbTipo.getValue(),
                                    nuovaDenom, null, null, null);
                            if (!ok) tutteOk = false;
                        }
                    }
                    if (!tutteOk) {
                        AlertHelper.mostra(Alert.AlertType.WARNING,
                                "Modifica parziale",
                                "Alcune occorrenze non sono state aggiornate",
                                "Per una o più date future il docente sta già tenendo un'altra lezione (oppure l'aula era occupata).",
                                4);
                    }
                }
                tabellaPrenotazioni.refresh();
            } catch (DatabaseException ex) {
                AlertHelper.mostra("Errore aggiornamento", "Impossibile modificare la prenotazione", ex.getMessage());
            }
        }
    }
}