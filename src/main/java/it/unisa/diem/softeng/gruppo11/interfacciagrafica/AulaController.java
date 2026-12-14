/**
 * @file AulaController.java
 * @brief Definisce il controller JavaFX per la gestione delle aule nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe AulaController, responsabile
 * della configurazione dei componenti grafici della sezione Aule, della validazione
 * dei moduli di inserimento e modifica, della ricerca filtrata in tempo reale e
 * del collegamento con AulaModel e PrenotazioneModel.
 *
 * @author Francesco Bonito, Sebastiano Centore
 * @date 12 Dicembre 2026
 * @version 2.0
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import java.net.URL;
import java.util.*;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Controller FXML per la vista di gestione e consultazione delle aule.
 *
 * La classe AulaController implementa Initializable e coordina le interazioni
 * dell'utente nella scheda Aule: inizializza le colonne della TableView (inclusi
 * badge grafici per l'elettrificazione e pulsanti di azione per dettagli, modifica
 * ed eliminazione), configura i filtri di ricerca dinamica tramite AulaCercaService
 * e gestisce l'inserimento e l'aggiornamento delle aule nel model.
 *
 * @see Initializable
 * @see AulaModel
 * @see PrenotazioneModel
 * @see AulaCercaService
 * @see Aula
 */
public class AulaController implements Initializable {
    private AulaCercaService serviceAttivo;
    private AulaModel model;
    private PrenotazioneModel prenotazioneModel;
    @FXML
    private TextField createAulaCodiceField;
    @FXML
    private TextField createAulaEdificioField;
    @FXML
    private TextField createAulaCapienzaField;
    @FXML
    private Button insertAulaButton;
    @FXML
    private TextField filterCodiceField;
    @FXML
    private TextField filterCapienzaField;
    @FXML
    private TableView<Aula> tableFilterResult;
    @FXML
    private TableColumn<Aula, String> codiceClm;
    @FXML
    private TableColumn<Aula, String> edificioClm;
    @FXML
    private TableColumn<Aula, String> capienzaClm;
    @FXML
    private TableColumn<Aula, String> nomeClm;
    @FXML
    private TableColumn<Aula, Void> azioniClm;
    @FXML
    private Label avvisiDisplay;
    @FXML
    private TextField createAulaNomeField;
    @FXML
    private TextField createAulaPianoField;
    @FXML
    private CheckBox createAulaElettrificataField;
    @FXML
    private TextField filterNomeField;
    @FXML
    private CheckBox elettrificazioneFillterButton;
    @FXML
    private TableColumn<Aula, String> pianoClm;
    @FXML
    private TableColumn<Aula, String> elettrificataClm;
    @FXML
    private Button resetSearchButton;
    @FXML
    private Button cercaButton;

    /**
     * @brief Inizializza i componenti grafici, i binding e i listener del controller.
     *
     * Configura le cell factory delle colonne della tabella delle aule (inclusa la
     * resa grafica a badge per l'elettrificazione e i pulsanti Info, Modifica ed Elimina),
     * imposta i formattatori e i listener sui campi di ricerca per avviare il filtraggio
     * asincrono, definisce i vincoli di validazione per l'inserimento di una nuova aula
     * e collega le azioni dei pulsanti di ricerca e reset. In questa fase i model non
     * sono ancora stati iniettati.
     *
     * @pre  Tutti i componenti annotati con @FXML sono stati iniettati correttamente dal FXMLLoader.
     * @param[in] url posizione utilizzata per risolvere i percorsi relativi dell'oggetto radice, oppure null se non nota
     * @param[in] rb  risorse utilizzate per localizzare l'oggetto radice, oppure null se non localizzato
     * @post La tabella, i filtri di ricerca, i vincoli di inserimento e i listener degli eventi sono configurati.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        codiceClm.setCellValueFactory(new PropertyValueFactory<>("codice"));
        edificioClm.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        capienzaClm.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        nomeClm.setCellValueFactory(new PropertyValueFactory<>("nome"));
        elettrificataClm.setCellValueFactory(c -> {
            String testo = c.getValue().isElettrificata() ? "Sì" : "No";
            return new SimpleStringProperty(testo);
        });
        elettrificataClm.setCellFactory(col -> new TableCell<Aula, String>() {
            private final Label badge = new Label();
            {
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else if ("Sì".equalsIgnoreCase(item.trim())) {
                    badge.setText("Sì");
                    badge.setStyle("-fx-background-color: #D1FAE5; -fx-text-fill: #065F46; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 2 10 2 10;");
                    setGraphic(badge);
                } else {
                    badge.setText("No");
                    badge.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #475569; -fx-background-radius: 6; -fx-padding: 2 10 2 10;");
                    setGraphic(badge);
                }
            }
        });
        pianoClm.setCellValueFactory(new PropertyValueFactory<>("piano"));
        azioniClm.setCellFactory(col -> new TableCell<Aula, Void>() {
            private final Button infoBtn = new Button("ⓘ Info");
            private final Button modificaBtn = new Button("✎ Modifica");
            private final Button eliminaBtn = new Button("🗑 Elimina");
            private final HBox box = new HBox(6, infoBtn, modificaBtn, eliminaBtn);

            {
                box.setAlignment(Pos.CENTER);
                String stileBase = "-fx-background-radius: 5; -fx-border-radius: 5; -fx-font-size: 11px; -fx-padding: 3 7 3 7;";
                infoBtn.setStyle(stileBase + "-fx-background-color: #F1F5F9; -fx-text-fill: #0B2240; -fx-border-color: #CBD5E1;");
                modificaBtn.setStyle(stileBase + "-fx-background-color: #F8FAFC; -fx-text-fill: #1E293B; -fx-border-color: #CBD5E1;");
                eliminaBtn.setStyle(stileBase + "-fx-background-color: #FEF2F2; -fx-text-fill: #B91C1C; -fx-border-color: #FECACA;");

                infoBtn.setTooltip(new Tooltip("Mostra i dettagli dell'aula"));
                infoBtn.setOnAction(e -> {
                    Aula a = getTableView().getItems().get(getIndex());
                    AlertHelper.mostra(Alert.AlertType.INFORMATION, "Informazioni Aula",
                            a.getCodice() + " - " + a.getNome(),
                            "Edificio: " + a.getEdificio()
                            + "\nPiano: " + a.getPiano()
                            + "\nCapienza: " + a.getCapienza() + " posti"
                            + "\nElettrificata: " + (a.isElettrificata() ? "Sì" : "No"));
                });

                modificaBtn.setOnAction(e -> apriDialogModifica(getTableView().getItems().get(getIndex())));
                eliminaBtn.setOnAction(e -> {
                    Aula a = getTableView().getItems().get(getIndex());
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare l'Aula " + a.getCodice() + " " + a.getNome() + "?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    AlertHelper.applicaStileDialog(conferma, "Conferma eliminazione", "");
                    conferma.showAndWait().ifPresent(risposta -> {
                        if (risposta == elimina) {
                            try {
                                model.rimuoviConPrenotazioni(a);
                            } catch (DatabaseException ex) {
                                AlertHelper.mostra("Aula non eliminabile", "Aula non eliminabile", ex.getMessage());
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

        // Capienza
        filterCapienzaField.setTextFormatter(new TextFormatter<>(c -> {
            if (!c.getControlNewText().matches("\\d*")) {
                return null;
            }
            String vecchioTesto = c.getControlText().trim();
            String nuovoTesto = c.getControlNewText().trim();
            if (!vecchioTesto.equals(nuovoTesto)) {
                Integer capienza = nuovoTesto.isEmpty() ? null : Integer.valueOf(nuovoTesto);
                lanciaCercaService(
                    filterCodiceField.getText().trim(),
                    filterNomeField.getText().trim(),
                    capienza,
                    elettrificazioneFillterButton.isSelected()
                );
            }
            return c;
        }));

        // Codice
        filterCodiceField.setTextFormatter(new TextFormatter<>(c -> {
            String vecchioTesto = c.getControlText().trim();
            String nuovoTesto = c.getControlNewText().trim();
            if (!vecchioTesto.equals(nuovoTesto)) {
                Integer capienza = StringUtils.isBlank(filterCapienzaField.getText())
                        ? null : Integer.valueOf(filterCapienzaField.getText().trim());
                lanciaCercaService(
                    nuovoTesto,
                    filterNomeField.getText().trim(),
                    capienza,
                    elettrificazioneFillterButton.isSelected()
                );
            }
            return c;
        }));

        // Nome
        filterNomeField.setTextFormatter(new TextFormatter<>(c -> {
            String vecchioTesto = c.getControlText().trim();
            String nuovoTesto = c.getControlNewText().trim();
            if (!vecchioTesto.equals(nuovoTesto)) {
                Integer capienza = StringUtils.isBlank(filterCapienzaField.getText())
                        ? null : Integer.valueOf(filterCapienzaField.getText().trim());
                lanciaCercaService(
                    filterCodiceField.getText().trim(),
                    nuovoTesto,
                    capienza,
                    elettrificazioneFillterButton.isSelected()
                );
            }
            return c;
        }));

        // Elettrificazione (CheckBox -> usa setOnAction, passa true se selezionata, false altrimenti)
        elettrificazioneFillterButton.setOnAction(e -> {
            Integer capienza = StringUtils.isBlank(filterCapienzaField.getText())
                    ? null : Integer.valueOf(filterCapienzaField.getText().trim());
            lanciaCercaService(
                filterCodiceField.getText().trim(),
                filterNomeField.getText().trim(),
                capienza,
                elettrificazioneFillterButton.isSelected()
            );
        });

        insertAulaButton.disableProperty().bind(
            createAulaCodiceField.textProperty().isEmpty()
            .or(createAulaNomeField.textProperty().isEmpty())
            .or(createAulaEdificioField.textProperty().isEmpty())
            .or(Bindings.createBooleanBinding(() -> !createAulaPianoField.getText().trim().matches("-?\\d+"), createAulaPianoField.textProperty()))
            .or(Bindings.createBooleanBinding(() -> !createAulaCapienzaField.getText().trim().matches("\\d+"), createAulaCapienzaField.textProperty())));

        // creazione aula
        insertAulaButton.setOnAction(e -> {
            String codice = createAulaCodiceField.getText().trim();
            String nome = createAulaNomeField.getText().trim();
            String edificio = createAulaEdificioField.getText().trim();
            int piano = Integer.parseInt(createAulaPianoField.getText().trim());
            int capienza = Integer.parseInt(createAulaCapienzaField.getText().trim());
            boolean elettrificata = createAulaElettrificataField.isSelected();
            Aula newAula = new Aula(codice, nome, edificio, piano, capienza, elettrificata, true);
            try {
                if (model.aggiungi(newAula)) {
                    createAulaCodiceField.clear();
                    createAulaNomeField.clear();
                    createAulaEdificioField.clear();
                    createAulaPianoField.clear();
                    createAulaCapienzaField.clear();
                    createAulaElettrificataField.setSelected(false);
                } else
                    AlertHelper.mostra("Aula già presente", "Aula già presente", "Esiste già un'aula con codice " + codice + ".");
            } catch (DatabaseException ex) {
                AlertHelper.mostra("Aula già presente", "Aula già presente", ex.getMessage());
            }
        });

        resetSearchButton.setOnAction(e -> {
            if (serviceAttivo != null) serviceAttivo.cancel();
            filterCodiceField.clear();
            filterNomeField.clear();
            filterCapienzaField.clear();
            elettrificazioneFillterButton.setSelected(false);
            model.getLista().clear();
        });

        cercaButton.textProperty().bind(
        Bindings.when(filterCodiceField.textProperty().isNotEmpty()
                  .or(filterNomeField.textProperty().isNotEmpty()).or(filterCapienzaField.textProperty().isNotEmpty()))
                    .then("Cerca")
                    .otherwise("Cerca"));

        cercaButton.setOnAction(e -> {
            Integer capienza = StringUtils.isBlank(filterCapienzaField.getText())
                    ? null : Integer.valueOf(filterCapienzaField.getText().trim());
            lanciaCercaService(
                filterCodiceField.getText().trim(),
                filterNomeField.getText().trim(),
                capienza,
                null
            );
        });

        createAulaCapienzaField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("([1-9]\\d*)?") ? c : null));
        createAulaPianoField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("(-([1-9]\\d*)?)|(0|[1-9]\\d*)?") ? c : null));
    }

    /**
     * @brief Associa i model al controller e collega la tabella delle aule alla lista osservabile.
     *
     * Memorizza i riferimenti ad AulaModel e PrenotazioneModel e imposta la lista
     * osservabile delle aule come sorgente dati della TableView. Può essere invocato
     * una sola volta durante il ciclo di vita del controller.
     *
     * @pre  Il metodo non è già stato invocato (this.model == null) e i parametri non sono null.
     * @param[in] model             modello delle aule da associare al controller
     * @param[in] prenotazioneModel modello delle prenotazioni utilizzato per la gestione integrata dei vincoli
     * @post Il controller è collegato ai model e tableFilterResult visualizza gli elementi di model.getLista().
     * @throws IllegalStateException se il model è già stato inizializzato in precedenza
     */
    public void initModel(AulaModel model, PrenotazioneModel prenotazioneModel) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.prenotazioneModel = prenotazioneModel;
        tableFilterResult.setItems(model.getLista());
    }

    /**
     * @brief Avvia una nuova ricerca asincrona delle aule secondo i criteri specificati.
     *
     * Interrompe l'eventuale istanza precedente di AulaCercaService ancora in esecuzione
     * per evitare sovrapposizioni, istanzia e avvia un nuovo servizio con i filtri
     * passati come parametri e associa l'etichetta avvisiDisplay ai messaggi di stato
     * del task.
     *
     * @pre  model non è null.
     * @param[in] codice        codice o sottostringa dell'aula da cercare (può essere null o vuoto)
     * @param[in] nome          nome o sottostringa dell'aula da cercare (può essere null o vuoto)
     * @param[in] capienza      capienza minima richiesta (può essere null)
     * @param[in] elettrificata presenza di elettrificazione richiesta (può essere null)
     * @post Un nuovo AulaCercaService è avviato in background e avvisiDisplay riflette lo stato dell'operazione.
     */
    public void lanciaCercaService(String codice, String nome, Integer capienza, Boolean elettrificata) {
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new AulaCercaService(model, codice, nome, capienza, elettrificata);
        serviceAttivo.start();
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
    }

    /**
     * @brief Apre una finestra di dialogo modale per la modifica dei dati di un'aula.
     *
     * Mostra un modulo precompilato con gli attributi dell'aula selezionata, mantenendo
     * disabilitato il campo del codice identificativo. Il pulsante di salvataggio viene
     * abilitato solo quando i campi obbligatori (nome, edificio e capienza) sono valorizzati;
     * alla conferma aggiorna l'aula tramite il model e forza l'aggiornamento della tabella.
     *
     * @pre  a non è null; model e tableFilterResult sono inizializzati.
     * @param[in] a aula selezionata da modificare
     * @post Se l'utente conferma con "Salva" e non si verificano errori sul database,
     *       i dati dell'aula vengono aggiornati nel model e nella tabella.
     */
    private void apriDialogModifica(Aula a) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tableFilterResult.getScene().getWindow());
        dialog.setTitle("Modifica aula");
        dialog.setHeaderText("Modifica i dati dell' aula");

        TextField codiceField = new TextField(a.getCodice());
        codiceField.setDisable(true);
        TextField edificioField = new TextField(a.getEdificio());
        TextField pianoField = new TextField(String.valueOf(a.getPiano()));
        TextField capienzaField = new TextField(String.valueOf(a.getCapienza()));
        CheckBox elettrificataField = new CheckBox();
        elettrificataField.setSelected(a.isElettrificata());
        TextField nomeField = new TextField(a.getNome());

        capienzaField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("([1-9]\\d*)?") ? c : null));
        pianoField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("(-([1-9]\\d*)?)|(0|[1-9]\\d*)?") ? c : null));
        
        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        double larghezzaCampo = 360;
        ColumnConstraints colLabel = new ColumnConstraints(130);
        ColumnConstraints colInput = new ColumnConstraints(larghezzaCampo);
        colInput.setFillWidth(true);
        griglia.getColumnConstraints().addAll(colLabel, colInput);
        griglia.addRow(0, new Label("Codice"), codiceField);
        griglia.addRow(1, new Label("Nome"), nomeField);
        griglia.addRow(2, new Label("Edificio"), edificioField);
        griglia.addRow(3, new Label("Piano"), pianoField);
        griglia.addRow(4, new Label("Capienza"), capienzaField);
        griglia.addRow(5, new Label("Elettrificata"), elettrificataField);
        dialog.getDialogPane().setContent(griglia);
        
        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(salva, ButtonType.CANCEL);

        Node salvaBtn = dialog.getDialogPane().lookupButton(salva);
        salvaBtn.disableProperty().bind(
            Bindings.createBooleanBinding(() -> edificioField.getText().trim().isEmpty(), edificioField.textProperty())
            .or(Bindings.createBooleanBinding(() -> nomeField.getText().trim().isEmpty(), nomeField.textProperty()))
            .or(Bindings.createBooleanBinding(() -> !pianoField.getText().trim().matches("-?\\d+"), pianoField.textProperty()))
            .or(Bindings.createBooleanBinding(() -> !capienzaField.getText().trim().matches("[1-9]\\d*"), capienzaField.textProperty())));
           
        AlertHelper.applicaStileDialog(dialog, "Modifica Aula", "");      
        dialog.showAndWait().ifPresent(risposta -> {
            if (risposta == salva) {
                String nome = nomeField.getText().trim();
                String edificio = edificioField.getText().trim();
                int piano = Integer.parseInt(pianoField.getText().trim());
                int capienza = Integer.parseInt(capienzaField.getText().trim());
                boolean elettrificata = elettrificataField.isSelected();

                try {
                    model.modifica(a, nome, edificio, piano, capienza, elettrificata);
                } catch (DatabaseException ex) {
                    AlertHelper.mostra("Errore di aggiornamento", "Impossibile modificare l'aula", ex.getMessage());
                }
                tableFilterResult.refresh();
            }
        });
    }
}