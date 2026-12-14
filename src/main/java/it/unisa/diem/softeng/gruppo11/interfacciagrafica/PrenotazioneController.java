/**
 * @file PrenotazioneController.java
 * @brief Definisce il controller JavaFX per la gestione delle prenotazioni nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe PrenotazioneController, responsabile
 * della configurazione dei componenti grafici della sezione Prenotazioni, della ricerca
 * rapida delle aule disponibili, dell'inserimento di prenotazioni singole e ricorrenti,
 * della ricerca filtrata in tabella e delle operazioni di modifica ed eliminazione.
 *
 * @author Francesco Annecchiarico, Francesco Bonito, Sebastiano Centore
 * @date 13 Dicembre 2026
 * @version 2.0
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
 * @brief Controller FXML per la vista di gestione e consultazione delle prenotazioni.
 *
 * La classe PrenotazioneController implementa Initializable e coordina tutte le
 * funzionalità della scheda Prenotazioni: verifica istantanea della disponibilità
 * delle aule in una fascia oraria, creazione di prenotazioni singole o ricorrenti su
 * più giorni settimanali con controllo dei conflitti del docente, filtraggio
 * asincrono dell'elenco tramite PrenotazioneCercaService e gestione modale delle
 * modifiche e cancellazioni (singole, parziali o sull'intera serie ricorrente).
 *
 * @see Initializable
 * @see PrenotazioneModel
 * @see AulaModel
 * @see DocenteModel
 * @see PrenotazioneCercaService
 * @see Prenotazione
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
    @FXML
    private HBox hboxSingola;
    @FXML
    private HBox hboxTermineRicorrenza;
    @FXML
    private HBox hboxRipetizione;
    @FXML
    private DatePicker filterDataSelectorFine;

    private static final int dataOraFineDefault = 19;
    private static final int dataOraInizioDefault = 8;
    
    /**
     * @brief Inizializza i componenti grafici, i binding, i DatePicker e i listener del controller.
     *
     * Configura il reset automatico dell'aula al variare dei parametri temporali,
     * inizializza gli spinner, i binding di validazione del modulo di inserimento e
     * le colonne della tabella delle prenotazioni. Imposta i vincoli sulle date
     * minime selezionabili, personalizza i ComboBox vuoti e registra i gestori di
     * evento per la selezione del docente, la ricerca filtrata delle prenotazioni,
     * la consultazione delle aule libere, l'inserimento di nuove prenotazioni e il
     * caricamento dinamico delle aule disponibili all'apertura della tendina.
     *
     * @pre  Tutti i componenti annotati con @FXML sono stati iniettati correttamente dal FXMLLoader.
     * @param[in] url posizione utilizzata per risolvere i percorsi relativi dell'oggetto radice, oppure null se non nota
     * @param[in] rb  risorse utilizzate per localizzare l'oggetto radice, oppure null se non localizzato
     * @post Tutti i controlli della vista Prenotazioni, i binding e i listener risultano configurati.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        configuraResetAula();
        configuraSpinners();
        configuraBindingInserisci();
        initTabella();

        configuraDatePickerMinimo(newPrenotazioneData, null);
        configuraDatePickerMinimo(newPrenotazioneTermineRicorrenza, newPrenotazioneData);
        configuraDatePickerMinimo(filterDataSelectorFine,filterDataSelector);

        cercaDataDisponibili.setEditable(false);
        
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

        cercaButton.setOnAction(e -> {
            LocalDate dataInizio = filterDataSelector.getValue();
            LocalDate dataFine = filterDataSelectorFine.getValue(); 

            LocalTime oraInizio = LocalTime.of(filterOraInizioOre.getValue(), filterOraInizioMin.getValue());
            LocalTime oraFine = LocalTime.of(filterOraFineOre.getValue(), filterOraFineMin.getValue());
            boolean fineDefault = filterOraFineOre.getValue() == dataOraFineDefault && filterOraFineMin.getValue() == 0;

            LocalDateTime dataOraInizioParsed = (dataInizio != null)
                    ? LocalDateTime.of(dataInizio, oraInizio)
                    : null;

            LocalDateTime dataOraFineParsed = null;
            if (dataFine != null) {
                // Se è stata scelta una data di fine esplicita, imposta sempre il limite superiore
                dataOraFineParsed = LocalDateTime.of(dataFine, oraFine);
            } else if (dataInizio != null && !fineDefault) {
                // Se è scelta solo la data di inizio ma l'ora di fine è stata modificata, filtra su quel singolo giorno
                dataOraFineParsed = LocalDateTime.of(dataInizio, oraFine);
            }

            String codiceAula = (filterAulaSearch.getValue() != null)
                    ? filterAulaSearch.getValue().getCodice() : null;
            String emailDocente = (filterPrenotazioneScegliDocente.getValue() != null)
                    ? filterPrenotazioneScegliDocente.getValue().getEmail() : null;
            String denominazione = filterPrenotazioneDenominazioneAttivita.getText().trim();

            lanciaCercaService(codiceAula, emailDocente, denominazione.isEmpty() ? null : denominazione, null, dataOraInizioParsed, dataOraFineParsed, model, docenteModel, aulaModel, null);
        });
        
        filterDataSelector.setOnAction(e -> filterDataSelectorFine.setValue(null));
        
        cercaAuleDisponibiliBtn.setOnAction(e -> {
            List<Aula> auleLibere = null;
            LocalDate data = cercaDataDisponibili.getValue();
            LocalDateTime dataInizio = LocalDateTime.of(data, LocalTime.of(cercaOraInizioDisponibileOre.getValue(), cercaOraInizioDisponibileMin.getValue()));
            LocalDateTime dataFine = LocalDateTime.of(data, LocalTime.of(cercaOraFineDisponibileOre.getValue(), cercaOraFineDisponibileMin.getValue()));
            List<LocalDateTime[]> intervallo = new ArrayList<>();
            intervallo.add(new LocalDateTime[]{dataInizio, dataFine});
            try {
                auleLibere = model.getAuleLibere(intervallo);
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

            tabellaAule.getColumns().addAll(Arrays.asList(nomeClm, codiceClm, edificioClm, pianoClm, capienzaClm, elettrificataClm));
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
            AlertHelper.applicaStileDialog(dialog, "Conferma eliminazione", "");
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

            boolean ricorrenza = newPrenotazioneSiRicorrenza.isSelected();
            LocalDate dataFineRicorrenza = newPrenotazioneTermineRicorrenza.getValue();

            // Calcola tutti gli intervalli (singolo o ricorrenti) e verifica se il docente è già impegnato
            List<LocalDateTime[]> intervalli = calcolaIntervalliPrenotazione(data, dataFineRicorrenza);
            String messaggioErrore = model.verificaDisponibilitaDocente(docente, intervalli);
            if (messaggioErrore != null) {
                // mostra un messaggio di errore che si chiude da solo dopo 15 secondi
                AlertHelper.mostra(Alert.AlertType.WARNING,
                        "Docente non disponibile",
                        "Conflitto di orario",
                        messaggioErrore,
                        15);
                return; // Interrompe l'inserimento e mantiene intatti tutti i campi del form
            }

            // Inserimento delle prenotazioni sul DB
            String idRicorrenza = ricorrenza ? UUID.randomUUID().toString() : null;
            try {
                for (LocalDateTime[] slot : intervalli) {
                    Prenotazione p = new Prenotazione(
                            UUID.randomUUID().toString(),
                            aula,
                            docente,
                            attivita,
                            denominazioneAttivita,
                            slot[0],
                            slot[1],
                            operatorePrenotante.getTokenAccount(),
                            idRicorrenza);
                    model.aggiungi(p);
                }
                resetCampiPrenotazione();
            } catch (DatabaseException ex) {
                Logger.getLogger(PrenotazioneController.class.getName()).log(Level.SEVERE, null, ex);
                AlertHelper.mostra("Errore inserimento", "Impossibile inserire la prenotazione", ex.getMessage());
            }
        });

        newPrenotazioneScegliAula.setOnShowing(e -> {
            LocalDate dataInizio = newPrenotazioneData.getValue();
            LocalDate dataFine = newPrenotazioneTermineRicorrenza.isDisable() ? null : newPrenotazioneTermineRicorrenza.getValue();
            List<LocalDateTime[]> intervalli = calcolaIntervalliPrenotazione(dataInizio, dataFine);
            try {
                List<Aula> libereRicorrenza = model.getAuleLibere(intervalli);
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
     *         colonna tramite setCellFactory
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
     * @brief Calcola la lista degli intervalli temporali [inizio, fine] per la prenotazione corrente.
     *
     * Se è selezionata la prenotazione singola, costruisce un'unica coppia [inizio, fine]
     * combinando dataInizio con gli orari impostati negli spinner della fascia singola;
     * se è attiva la ricorrenza, raccoglie i giorni e le relative fasce orarie dal
     * selettore settimanale e delega al model la generazione di tutti gli slot fino
     * a dataFine.
     *
     * @pre  dataInizio non è null; se la ricorrenza è selezionata, dataFine non è null e model è inizializzato.
     * @param[in] dataInizio data della prenotazione singola oppure data di inizio della ricorrenza
     * @param[in] dataFine   data di termine della ricorrenza (ignorata se la ricorrenza non è selezionata)
     * @post Lo stato dell'interfaccia grafica non viene modificato.
     * @return la lista di coppie [LocalDateTime inizio, LocalDateTime fine] corrispondenti agli slot richiesti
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
            intervalli = model.generaIntervalliRicorrenti(dataInizio, dataFine, 1, orariPerGiorno);
        }

        return intervalli;
    }

    /**
     * @brief Raccoglie dalla UI i giorni settimanali selezionati per la ricorrenza e le relative fasce orarie.
     *
     * Esamina ciascun RadioButton dei sette giorni della settimana nel MenuButton
     * della ricorrenza e inserisce in una EnumMap i soli giorni attivi associandoli
     * alla coppia [LocalTime inizio, LocalTime fine] letta dai rispettivi spinner.
     *
     * @pre  Tutti i RadioButton e gli Spinner dei giorni della settimana sono inizializzati.
     * @post I controlli della UI non vengono modificati.
     * @return una mappa che associa ogni DayOfWeek selezionato al relativo array [oraInizio, oraFine]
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

    /**
     * @brief Aggiunge alla mappa degli orari settimanali la fascia oraria di un giorno, se selezionato.
     *
     * Verifica lo stato di selezione del RadioButton associato al giorno indicato;
     * se risulta attivo, legge ore e minuti di inizio e fine dagli spinner forniti
     * e inserisce la coppia [LocalTime inizio, LocalTime fine] nella mappa.
     *
     * @pre  mappa, giorno, rb e tutti gli spinner non sono null.
     * @param[in,out] mappa     mappa in cui inserire l'associazione giorno -> [inizio, fine]
     * @param[in]     giorno    giorno della settimana da associare
     * @param[in]     rb        RadioButton che indica se il giorno è stato selezionato
     * @param[in]     dalleOre  spinner delle ore di inizio
     * @param[in]     dalleMin  spinner dei minuti di inizio
     * @param[in]     alleOre   spinner delle ore di fine
     * @param[in]     alleMin   spinner dei minuti di fine
     * @post Se rb è selezionato, mappa contiene la voce relativa a giorno; altrimenti mappa resta invariata.
     */
    private void aggiungiSeSelezionato(Map<DayOfWeek, LocalTime[]> mappa, DayOfWeek giorno, RadioButton rb, Spinner<Integer> dalleOre, Spinner<Integer> dalleMin, Spinner<Integer> alleOre, Spinner<Integer> alleMin) {
        if (rb.isSelected()) {
            LocalTime inizio = LocalTime.of(dalleOre.getValue(), dalleMin.getValue());
            LocalTime fine = LocalTime.of(alleOre.getValue(), alleMin.getValue());
            mappa.put(giorno, new LocalTime[]{inizio, fine});
        }
    }

    /**
     * @brief Configura i binding reattivi per l'abilitazione, la visibilità e la coerenza dei campi del modulo.
     *
     * Definisce i vincoli dichiarativi che abilitano il selettore delle aule e il
     * pulsante "Inserisci Prenotazione" solo quando tutti i campi obbligatori sono
     * valorizzati, l'orario di inizio precede quello di fine e, in caso di ricorrenza
     * attiva, sono stati impostati almeno un giorno settimanale e la data di termine.
     * Gestisce inoltre l'alternanza di abilitazione e visibilità tra modalità singola
     * e ricorrente e tra selezione da corsi e testo libero.
     *
     * @pre  Tutti i controlli FXML del form di creazione prenotazione sono stati inizializzati.
     * @post I binding su disableProperty, visibleProperty e managedProperty sono attivi sui controlli del form.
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

        newPrenotazioneTermineRicorrenza.disableProperty().bind(NewPrenotazioneNoRicorrenza.selectedProperty());

        newCorsi.disableProperty().bind(newPrenotazioneScegliCorsi.selectedProperty().not());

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
        BooleanProperty isNoRicorrente = NewPrenotazioneNoRicorrenza.selectedProperty();

        hboxSingola.visibleProperty().bind(isNoRicorrente);
        hboxSingola.managedProperty().bind(isNoRicorrente);

        RipetizioneLabel.visibleProperty().bind(isRicorrente);
        RipetizioneLabel.managedProperty().bind(isRicorrente);

        giornoRicorrenzaSelector.visibleProperty().bind(isRicorrente);
        giornoRicorrenzaSelector.managedProperty().bind(isRicorrente);

        newPrenotazioneTermineRicorrenza.visibleProperty().bind(isRicorrente);
        newPrenotazioneTermineRicorrenza.managedProperty().bind(isRicorrente);

        TermineRicorrenzaLabel.visibleProperty().bind(isRicorrente);
        TermineRicorrenzaLabel.managedProperty().bind(isRicorrente);
    }

    /**
     * @brief Configura le colonne e le celle interattive della tabella delle prenotazioni.
     *
     * Associa alle colonne i rispettivi attributi di Prenotazione, imposta la cell
     * factory formattata per data/ora di inizio e fine e popola la colonna delle
     * azioni con i pulsanti Info (dettagli completi della prenotazione), Modifica
     * (apertura del dialog modale) ed Elimina (conferma di eliminazione singola,
     * sull'intera serie ricorrente oppure ristretta a un intervallo di date).
     *
     * @pre  tabellaPrenotazioni e tutte le TableColumn associate sono state iniettate dal FXMLLoader.
     * @post Le colonne della tabella sono configurate con i rispettivi CellValueFactory e CellFactory.
     */
    private void initTabella() {
        dataInizioClm.setCellValueFactory(new PropertyValueFactory<>("DataOraInizio"));
        dataFineClm.setCellValueFactory(new PropertyValueFactory<>("DataOraFine"));
        dataInizioClm.setCellFactory(col -> cellaData());
        dataFineClm.setCellFactory(col -> cellaData());
        aulaClm.setCellValueFactory(new PropertyValueFactory<>("Aula"));
        docenteClm.setCellValueFactory(new PropertyValueFactory<>("docente"));
        attivitaClm.setCellValueFactory(new PropertyValueFactory<>("tipoAttivita"));

        azioniClm.setCellFactory(col -> new TableCell<Prenotazione, Void>() {
            private final Button infoBtn = new Button("ⓘ Info");
            private final Button modificaBtn = new Button("✎ Modifica");
            private final Button eliminaBtn = new Button("🗑 Elimina");
            private final HBox box = new HBox(6, infoBtn, modificaBtn, eliminaBtn);

            {
                box.setAlignment(Pos.CENTER);
                box.setAlignment(Pos.CENTER);
                infoBtn.setMinWidth(Region.USE_PREF_SIZE);
                modificaBtn.setMinWidth(Region.USE_PREF_SIZE);
                eliminaBtn.setMinWidth(Region.USE_PREF_SIZE);
                String stileBase = "-fx-background-radius: 5; -fx-border-radius: 5; -fx-font-size: 11px; -fx-padding: 3 7 3 7;";
                infoBtn.setStyle(stileBase + "-fx-background-color: #F1F5F9; -fx-text-fill: #0B2240; -fx-border-color: #CBD5E1;");
                modificaBtn.setStyle(stileBase + "-fx-background-color: #F8FAFC; -fx-text-fill: #1E293B; -fx-border-color: #CBD5E1;");
                eliminaBtn.setStyle(stileBase + "-fx-background-color: #FEF2F2; -fx-text-fill: #B91C1C; -fx-border-color: #FECACA;");
                modificaBtn.setOnAction(e -> {
                    Prenotazione p = getTableView().getItems().get(getIndex());
                    apriDialogModifica(p);
                });
                eliminaBtn.setOnAction(e -> {
                    Prenotazione p = getTableView().getItems().get(getIndex());
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());
                    conferma.setTitle("Conferma eliminazione");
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
                    }
                    
                    AlertHelper.applicaStileDialog(conferma, "Conferma eliminazione", "");
                    conferma.showAndWait().ifPresent(risposta -> {
                        try {
                            if (risposta == elimina) {
                                model.rimuovi(p);
                            } else if (risposta == eliminaRicorrente) {
                                model.eliminaPrenotazioneRicorrente(p, dpInizio.getValue(), dpFine.getValue());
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
                            : p.getDocente().getNome() + "\n " + p.getDocente().getCognome()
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

    /**
     * @brief Associa i model e l'operatore autenticato al controller, popolando i controlli della vista.
     *
     * Memorizza i riferimenti a PrenotazioneModel, AulaModel, DocenteModel e
     * Operatore, collega la tabella delle prenotazioni e i ComboBox di filtro e
     * inserimento alle rispettive liste osservabili, e carica l'elenco dei docenti
     * in background qualora non sia stato ancora popolato. Può essere invocato
     * una sola volta durante il ciclo di vita del controller.
     *
     * @pre  Il metodo non è già stato invocato (this.model == null) e i parametri non sono null.
     * @param[in] model         modello dati per la gestione delle prenotazioni
     * @param[in] aulaModel     modello dati per la gestione delle aule
     * @param[in] docenteModel  modello dati per la gestione dei docenti
     * @param[in] operatore     operatore autenticato che effettua le prenotazioni
     * @post Il controller è collegato ai model e tutti i selettori e la tabella risultano popolati.
     * @throws IllegalStateException se il model è già stato inizializzato in precedenza
     */
    public void initModel(PrenotazioneModel model, AulaModel aulaModel, DocenteModel docenteModel, Operatore operatore) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.aulaModel = aulaModel;
        this.docenteModel = docenteModel;
        this.operatorePrenotante = operatore;
        tabellaPrenotazioni.setItems(model.getLista());
        filterAulaSearch.setItems(aulaModel.getLista());
        if (docenteModel.getLista().isEmpty()) {
            new DocenteCercaService(docenteModel, "", "", "").start();
        }
        filterPrenotazioneScegliDocente.setItems(docenteModel.getLista());
        newPrenotazioneScegliDocente.setItems(docenteModel.getLista());
        newPrenotazioneScegliAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
    }

    /**
     * @brief Configura i valori iniziali e il comportamento ciclico di tutti gli Spinner della vista.
     *
     * Imposta gli orari predefiniti nei filtri di ricerca e scorre tramite reflection
     * tutti i campi di tipo Spinner dichiarati nel controller per disabilitarne
     * la modifica testuale diretta e attivare lo scorrimento circolare (wrapAround).
     *
     * @pre  Tutti gli Spinner FXML sono stati iniettati e possiedono una ValueFactory valida.
     * @post Tutti gli Spinner della classe non sono editabili manualmente e supportano il wrap-around.
     */
    private void configuraSpinners() {
        filterOraInizioOre.getValueFactory().setValue(dataOraInizioDefault);
        filterOraFineOre.getValueFactory().setValue(dataOraFineDefault);
        for (java.lang.reflect.Field f : getClass().getDeclaredFields()) {
            if (!Spinner.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Spinner<?> s = (Spinner<?>) f.get(this);
                if (s == null || s.getValueFactory() == null) continue;

                s.setEditable(false);
                s.getValueFactory().setWrapAround(true);
            } catch (IllegalAccessException ignored) {}
        }
    }

    /**
     * @brief Avvia una nuova ricerca asincrona delle prenotazioni e configura i controlli di filtro.
     *
     * Interrompe l'eventuale istanza precedente di PrenotazioneCercaService ancora
     * in esecuzione per evitare sovrapposizioni nella tabella, istanzia e avvia un
     * nuovo servizio con i parametri forniti e collega avvisiDisplay ai messaggi di
     * avanzamento. Imposta inoltre l'azione di reset dei filtri e il binding dinamico
     * dell'etichetta del pulsante di ricerca.
     *
     * @pre  model, docenteModel e aulaModel non sono null.
     * @param[in] aulaCodice    codice dell'aula prenotata da filtrare (può essere null o vuoto)
     * @param[in] docenteMail   email del docente da filtrare (può essere null o vuoto)
     * @param[in] tipoAttivita  tipo di attività da filtrare (può essere null)
     * @param[in] denominazione testo o sottostringa della denominazione da filtrare (può essere null o vuoto)
     * @param[in] dataOraInizio limite temporale iniziale della ricerca (può essere null)
     * @param[in] dataOraFine   limite temporale finale della ricerca (può essere null)
     * @param[in] model         modello delle prenotazioni da aggiornare
     * @param[in] docenteModel  modello dei docenti di riferimento
     * @param[in] aulaModel     modello delle aule di riferimento
     * @param[in] idRicorrenza  identificativo della ricorrenza da filtrare (può essere null)
     * @post Un nuovo PrenotazioneCercaService è avviato in background e avvisiDisplay riflette lo stato dell'operazione.
     */
    public void lanciaCercaService(String aulaCodice, String docenteMail, String tipoAttivita, String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, PrenotazioneModel model, DocenteModel docenteModel, AulaModel aulaModel, String idRicorrenza) {
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new PrenotazioneCercaService(aulaCodice, docenteMail, tipoAttivita, denominazione, dataOraInizio, dataOraFine, model, docenteModel, aulaModel, idRicorrenza);
        serviceAttivo.setOnFailed(e -> {
            Throwable errore = serviceAttivo.getException();
            if (errore != null) {
                errore.printStackTrace();
            }
        });
        serviceAttivo.start();
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));

        resetSearchButton.setOnAction(e -> {
            if (serviceAttivo != null) serviceAttivo.cancel();
            filterAulaSearch.setValue(null);
            filterPrenotazioneDenominazioneAttivita.clear();
            filterPrenotazioneScegliDocente.setValue(null);
            filterDataSelector.setValue(null);
            filterDataSelectorFine.setValue(null);
            filterOraInizioOre.getValueFactory().setValue(dataOraInizioDefault);
            filterOraInizioMin.getValueFactory().setValue(0);
            filterOraFineOre.getValueFactory().setValue(dataOraFineDefault);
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

    /**
     * @brief Ripristina tutti i campi del modulo di creazione prenotazione ai valori predefiniti.
     *
     * Azzera le selezioni dei ComboBox di aula, docente, attività e corsi, svuota
     * il campo testo libero, reimposta la data odierna, riseleziona le opzioni di
     * default ("Testo libero" e ricorrenza "No") e riporta agli orari iniziali
     * standard sia gli spinner della fascia singola sia tutti i giorni della ricorrenza.
     *
     * @pre  Tutti i controlli del form di inserimento prenotazione sono inizializzati.
     * @post Il modulo di creazione prenotazione è riportato allo stato iniziale pulito.
     */
    private void resetCampiPrenotazione() {
        newPrenotazioneScegliAula.getSelectionModel().clearSelection();
        newPrenotazioneScegliDocente.getSelectionModel().clearSelection();
        newPrenotazioneScegliAttivita.getSelectionModel().clearSelection();
        newCorsi.getSelectionModel().clearSelection();
        newCorsi.getItems().clear();

        newPrenotazioneDenominazioneAttivita.clear();
        newPrenotazioneData.setValue(LocalDate.now());
        newPrenotazioneTermineRicorrenza.setValue(null);

        newPrenotazioneScegliCorsi.setSelected(false);
        newPrenotazioneTestoLibero.setSelected(true);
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

    /**
     * @brief Registra i listener per invalidare automaticamente l'aula selezionata al cambio di data o orario.
     *
     * Associa l'invocazione di invalidaSceltaAula() a tutti i controlli temporali
     * del form (DatePicker, RadioButton della ricorrenza e Spinner delle fasce
     * orarie singole e settimanali), garantendo che non resti selezionata un'aula
     * potenzialmente occupata nella nuova fascia oraria.
     *
     * @pre  Tutti i controlli temporali del form di inserimento sono inizializzati.
     * @post Qualsiasi modifica a date, ricorrenza o orari azzera la selezione corrente di newPrenotazioneScegliAula.
     */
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

    /**
     * @brief Azzera la selezione corrente nel ComboBox delle aule se presente.
     *
     * Verifica se newPrenotazioneScegliAula contiene un'aula selezionata e, in
     * caso affermativo, ne reimposta il valore a null costringendo l'utente a
     * rieffettuare la scelta tra le aule libere per la nuova fascia oraria.
     *
     * @pre  newPrenotazioneScegliAula non è null.
     * @post newPrenotazioneScegliAula.getValue() è null.
     */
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
     * @pre  target non è null.
     * @param[in] target      il DatePicker da configurare
     * @param[in] riferimento il DatePicker da cui ricavare la data minima consentita;
     *                        può essere null per impostare come soglia la data odierna
     * @post target non è modificabile manualmente e disabilita le date precedenti
     *       alla data selezionata in riferimento (o alla data odierna se riferimento è null o vuoto)
     */
    private void configuraDatePickerMinimo(DatePicker target, DatePicker riferimento) {
        target.setEditable(false);
        target.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate soglia = (riferimento != null) ? riferimento.getValue() : LocalDate.now();
                if (date != null && soglia != null && date.isBefore(soglia)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;");
                }
            }
        });
    }

    /**
     * @brief Configura un ComboBox per mostrare una voce disabilitata personalizzata quando contiene un elemento nullo.
     *
     * Imposta una cellFactory personalizzata sulla tendina del ComboBox in modo
     * che un elemento null venga renderizzato come testo informativo disabilitato
     * in corsivo grigio, mentre gli elementi non null vengono visualizzati normalmente.
     *
     * @pre  comboBox e messaggioVuoto non sono null.
     * @param[in] comboBox       il ComboBox da configurare
     * @param[in] messaggioVuoto il testo da mostrare come voce non selezionabile quando l'elemento è null
     * @post Le celle del menu a tendina del comboBox visualizzano messaggioVuoto in stile disabilitato se l'elemento è null,
     *       altrimenti mostrano la rappresentazione testuale dell'elemento selezionabile.
     */
    private <T> void configuraComboBoxVuoto(ComboBox<T> comboBox, String messaggioVuoto) {
        comboBox.setCellFactory(listView -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setDisable(false);
                } else if (item == null) {
                    setText(messaggioVuoto);
                    setDisable(true);
                    setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
                } else {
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
     * (data/ora fisse, docente, tipo di attività, denominazione e aula), caricando
     * dinamicamente le aule libere per la fascia oraria della singola prenotazione o per
     * tutte le occorrenze future della ricorrenza. Alla conferma con "Salva" oppure
     * "Salva per tutte le future", verifica i vincoli di disponibilità di aula e docente
     * e aggiorna la prenotazione nel model e nella tabella.
     *
     * @pre  p non è null; model, aulaModel, docenteModel e tabellaPrenotazioni sono inizializzati.
     * @param[in] p la prenotazione da modificare
     * @post Se l'utente conferma, i vincoli di disponibilità sono rispettati e non si
     *       verificano errori sul database, la prenotazione (o le sue occorrenze future)
     *       viene aggiornata e la tabella viene ricaricata; altrimenti viene mostrato
     *       un avviso e non viene applicata alcuna modifica.
     */
    private void apriDialogModifica(Prenotazione p) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tabellaPrenotazioni.getScene().getWindow());
        dialog.setTitle("Modifica prenotazione");

        ButtonType salvaBtn = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType salvaFutureBtn = new ButtonType("Salva per tutte le future", ButtonBar.ButtonData.OK_DONE);
        ButtonType annullaBtn = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(annullaBtn, salvaBtn);
        if (p.getIdRicorrenza() != null) {
            dialog.getDialogPane().getButtonTypes().add(salvaFutureBtn);
        }

        double larghezzaCampo = 370;
        double altezzaCampo = 32;

        ComboBox<Docente> cbDocente = new ComboBox<>(docenteModel.getLista());
        cbDocente.setValue(p.getDocente());
        cbDocente.setPrefSize(larghezzaCampo, altezzaCampo);
        cbDocente.setMaxWidth(Double.MAX_VALUE);
        cbDocente.setMaxHeight(altezzaCampo);

        ComboBox<TipoAttivita> cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        cbTipo.setValue(p.getTipoAttivita());
        cbTipo.setPrefSize(larghezzaCampo, altezzaCampo);
        cbTipo.setMaxWidth(Double.MAX_VALUE);
        cbTipo.setMaxHeight(altezzaCampo);

        TextField tfDenominazione = new TextField(p.getDenominazioneAttivita());
        tfDenominazione.setPrefSize(larghezzaCampo, altezzaCampo);
        tfDenominazione.setMaxWidth(Double.MAX_VALUE);
        tfDenominazione.setMaxHeight(altezzaCampo);

        ComboBox<Aula> cbAula = new ComboBox<>(FXCollections.observableArrayList(p.getAula()));
        cbAula.setValue(p.getAula());
        cbAula.setPrefSize(larghezzaCampo, altezzaCampo);
        cbAula.setMaxWidth(Double.MAX_VALUE);
        cbAula.setMaxHeight(altezzaCampo);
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
                List<Aula> libere = new ArrayList<>(model.getAuleLibere(intervalli));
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
        ColumnConstraints colLabel = new ColumnConstraints(120);
        ColumnConstraints colInput = new ColumnConstraints(larghezzaCampo);
        colInput.setMaxWidth(larghezzaCampo);
        grid.getColumnConstraints().addAll(colLabel, colInput);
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

        AlertHelper.applicaStileDialog(dialog, "Modifica Prenotazione", "");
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
                    if (model.modificaRicorrenzeFuture(p, cbAula.getValue(), cbDocente.getValue(), cbTipo.getValue(), nuovaDenom) == false) {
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