/**
 * @file DocenteController.java
 * @brief Definisce il controller JavaFX per la gestione dei docenti nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe DocenteController, responsabile
 * della configurazione dei componenti grafici della sezione Docenti, della validazione
 * dei moduli di inserimento e modifica, della gestione dei corsi sostenuti dai docenti,
 * della ricerca filtrata in tempo reale e del collegamento con DocenteModel.
 *
 * @author Sebastiano Centore, Francesco Annecchiarico
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.util.*;
import javafx.beans.binding.*;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.layout.*;

/**
 * @brief Controller FXML per la vista di gestione e consultazione dei docenti.
 *
 * La classe DocenteController implementa Initializable e coordina le interazioni
 * dell'utente nella scheda Docenti: inizializza le colonne della TableView (inclusi
 * i pulsanti di azione per dettagli, modifica ed eliminazione), configura i filtri
 * di ricerca dinamica tramite DocenteCercaService e gestisce l'inserimento dei
 * docenti e l'associazione dei relativi corsi nel model.
 *
 * @see Initializable
 * @see DocenteModel
 * @see DocenteCercaService
 * @see Docente
 */
public class DocenteController implements Initializable {
    /**
     * Mantiene il riferimento all'ultima ricerca avviata per poterla
     * interrompere se ne parte una nuova o al reset.
     */
    private DocenteCercaService serviceAttivo;
    private DocenteModel model;

    @FXML private TextField createDocenteNomeField;
    @FXML private TextField createDocenteCognomeField;
    @FXML private TextField createDocenteEmailField;
    @FXML private TextField createDocenteDipartimentoField;
    @FXML private Button InsertDocenteButton;
    @FXML private TableView<Docente> tableFilterResult;
    @FXML private TableColumn<Docente, String> nomeClm;
    @FXML private TableColumn<Docente, String> cognomeClm;
    @FXML private TableColumn<Docente, String> emailClm;
    @FXML private TableColumn<Docente, String> dipartimentoClm;
    @FXML private TableColumn<Docente, Void> azioniClm;
    @FXML
    private TextField filterCognomeField;

    @FXML
    private Button resetSearchButton;
    @FXML
    private Button cercaButton;
    @FXML
    private Label avvisiDisplay;
    @FXML
    private TextField filterEmailField;
    @FXML
    private TextField filterDipartimentoField;
    @FXML
    private ComboBox<Docente> docentePicker;
    @FXML
    private TextField insertNewCorso;
    @FXML
    private Button InsertCorsoButton;

    /**
     * @brief Inizializza i componenti grafici, i binding e i listener del controller.
     *
     * Configura le cell factory delle colonne della tabella dei docenti (inclusi
     * i pulsanti Info, Modifica ed Elimina), imposta i vincoli di validazione
     * sintattica sull'email e sui campi obbligatori per l'inserimento di un nuovo
     * docente, collega i listener sui campi di filtro per avviare la ricerca asincrona
     * e gestisce l'aggiunta rapida di un corso al docente selezionato. In questa
     * fase il model non è ancora disponibile.
     *
     * @pre  Tutti i componenti annotati con @FXML sono stati iniettati correttamente dal FXMLLoader.
     * @param[in] url posizione utilizzata per risolvere i percorsi relativi dell'oggetto radice, oppure null se non nota
     * @param[in] rb  risorse utilizzate per localizzare l'oggetto radice, oppure null se non localizzato
     * @post La tabella, i filtri di ricerca, i vincoli di inserimento e i listener degli eventi sono configurati.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Colonne: il nome della property corrisponde al getter (getNome -> "nome")
        nomeClm.setCellValueFactory(new PropertyValueFactory<>("nome"));
        cognomeClm.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        emailClm.setCellValueFactory(new PropertyValueFactory<>("email"));
        dipartimentoClm.setCellValueFactory(new PropertyValueFactory<>("dipartimento"));

        azioniClm.setCellFactory(col -> new TableCell<Docente, Void>() {
            private final Button infoBtn = new Button("ⓘ Info");
            private final Button modificaBtn = new Button("✎ Modifica");
            private final Button eliminaBtn = new Button("🗑 Elimina");
            private final HBox box = new HBox(6, infoBtn, modificaBtn, eliminaBtn);

            {
                box.setAlignment(Pos.CENTER);
                infoBtn.setMinWidth(Region.USE_PREF_SIZE);
                modificaBtn.setMinWidth(Region.USE_PREF_SIZE);
                eliminaBtn.setMinWidth(Region.USE_PREF_SIZE);

                String stileBase = "-fx-background-radius: 5; -fx-border-radius: 5; -fx-font-size: 11px; -fx-padding: 3 7 3 7;";
                infoBtn.setStyle(stileBase + "-fx-background-color: #F1F5F9; -fx-text-fill: #0B2240; -fx-border-color: #CBD5E1;");
                modificaBtn.setStyle(stileBase + "-fx-background-color: #F8FAFC; -fx-text-fill: #1E293B; -fx-border-color: #CBD5E1;");
                eliminaBtn.setStyle(stileBase + "-fx-background-color: #FEF2F2; -fx-text-fill: #B91C1C; -fx-border-color: #FECACA;");

                infoBtn.setTooltip(new Tooltip("Mostra i dati e i corsi del docente"));
                modificaBtn.setOnAction(e -> apriDialogModifica(getTableView().getItems().get(getIndex())));

                infoBtn.setOnAction(e -> {
                    Docente d = getTableView().getItems().get(getIndex());

                    List<String> elencoCorsi = d.getCorsiSostenuti();
                    String corsi = (elencoCorsi == null || elencoCorsi.isEmpty()) ? "Nessun corso" : String.join(", ", elencoCorsi);

                    AlertHelper.mostra(Alert.AlertType.INFORMATION, "Informazioni Docente",
                            d.getNome() + " " + d.getCognome(),
                            "Email: " + d.getEmail()
                            + "\nDipartimento: " + d.getDipartimento()
                            + "\nCorsi: " + corsi);
                });

                eliminaBtn.setOnAction(e -> {
                    Docente d = getTableView().getItems().get(getIndex());
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare il docente " + d.getNome() + " " + d.getCognome() + "?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    AlertHelper.applicaStileDialog(conferma, "Conferma eliminazione", "");
                    conferma.showAndWait().ifPresent(risposta -> {
                        if (risposta == elimina) {
                            try {
                                model.rimuoviConPrenotazioni(d);
                            } catch (DatabaseException ex) {
                                AlertHelper.mostra("Docente non eliminabile", "Docente non eliminabile", ex.getMessage());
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
                    AlertHelper.mostra("Docente già presente", "Docente già presente", "Esiste già un docente con email " + email + ".");
                }
            } catch (DatabaseException ex) {
               AlertHelper.mostra("Docente già presente", "Docente già presente", ex.getMessage());
            }
        });

        cercaButton.setOnAction(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(), filterDipartimentoField.getText());
        });

        // ACTION CHE INTERCETTANO CAMBIAMENTI
        filterCognomeField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(), filterDipartimentoField.getText());
        });
        filterEmailField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(), filterDipartimentoField.getText());
        });
        filterDipartimentoField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(), filterDipartimentoField.getText());
        });
        resetSearchButton.setOnAction(e -> {
            if (serviceAttivo != null) serviceAttivo.cancel();
            filterCognomeField.clear();
            filterEmailField.clear();
            filterDipartimentoField.clear();
            model.getLista().clear();
        });
        InsertCorsoButton.disableProperty().bind(Bindings.createBooleanBinding(() -> insertNewCorso.getText().isEmpty() || docentePicker.getValue() == null, insertNewCorso.textProperty(), docentePicker.valueProperty()));

        InsertCorsoButton.setOnAction(e -> {
            String corso = insertNewCorso.getText();
            Docente docente = docentePicker.getValue();
            model.getElenco().aggiungiCorsoDocente(docente, corso);
            AlertHelper.mostra(Alert.AlertType.INFORMATION, "Corso aggiunto", "Al docente " + docente.getCognome() + " " + docente.getNome() + " è stato aggiunto il corso " + corso, "Il docente ha i seguenti corsi: " + docente.getCorsiSostenuti(), 2);
            insertNewCorso.clear();
        });
    }

    /**
     * @brief Associa il model al controller e collega la tabella e il selettore docenti alla lista osservabile.
     *
     * Memorizza il riferimento a DocenteModel e imposta la lista osservabile dei
     * docenti sia come sorgente dati della TableView sia come elenco selezionabile
     * nel ComboBox docentePicker. Può essere invocato una sola volta durante il
     * ciclo di vita del controller.
     *
     * @pre  Il metodo non è già stato invocato (this.model == null) e model non è null.
     * @param[in] model modello dei docenti da associare al controller
     * @post Il controller è collegato al model, e sia tableFilterResult sia docentePicker
     *       visualizzano gli elementi di model.getLista().
     * @throws IllegalStateException se il model è già stato inizializzato in precedenza
     */
    public void initModel(DocenteModel model) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        tableFilterResult.setItems(model.getLista());
        docentePicker.setItems(model.getLista());
    }

    /**
     * @brief Avvia una nuova ricerca asincrona dei docenti secondo i criteri specificati.
     *
     * Interrompe l'eventuale istanza precedente di DocenteCercaService ancora in esecuzione
     * per evitare sovrapposizioni, istanzia e avvia un nuovo servizio con i filtri
     * passati come parametri e associa l'etichetta avvisiDisplay ai messaggi di stato
     * del task.
     *
     * @pre  model non è null.
     * @param[in] cognome      cognome o sottostringa del docente da cercare (può essere null o vuoto)
     * @param[in] email        email istituzionale o sottostringa da cercare (può essere null o vuoto)
     * @param[in] dipartimento dipartimento o sottostringa da cercare (può essere null o vuoto)
     * @post Un nuovo DocenteCercaService è avviato in background e avvisiDisplay riflette lo stato dell'operazione.
     */
    public void lanciaCercaService(String cognome, String email, String dipartimento) {
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new DocenteCercaService(model, cognome, email, dipartimento);
        serviceAttivo.start();
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
    }

    /**
     * @brief Apre una finestra di dialogo modale per la modifica dei dati anagrafici e dei corsi di un docente.
     *
     * Mostra un modulo precompilato con gli attributi del docente selezionato, mantenendo
     * disabilitato il campo dell'email istituzionale. Consente inoltre di visualizzare,
     * aggiungere, modificare inline o rimuovere i corsi sostenuti dal docente tramite
     * una ListView editabile. Alla conferma con "Salva" aggiorna i dati anagrafici
     * nel model e forza l'aggiornamento della tabella.
     *
     * @pre  d non è null; model e tableFilterResult sono inizializzati.
     * @param[in] d docente selezionato da modificare
     * @post Se l'utente conferma con "Salva" e non si verificano errori sul database,
     *       i dati del docente risultano aggiornati nel model e nella tabella.
     */
    private void apriDialogModifica(Docente d) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tableFilterResult.getScene().getWindow());
        dialog.setTitle("Modifica docente");

        TextField nomeField = new TextField(d.getNome());
        TextField cognomeField = new TextField(d.getCognome());
        TextField emailField = new TextField(d.getEmail());
        emailField.setDisable(true);
        TextField dipartimentoField = new TextField(d.getDipartimento());

        // --- gestione corsi ---
        ObservableList<String> corsiLista = FXCollections.observableArrayList();
        if (d.getCorsiSostenuti() != null) corsiLista.setAll(d.getCorsiSostenuti());
        ListView<String> corsiView = new ListView<>(corsiLista);
        corsiView.setPrefHeight(100);
        corsiView.setEditable(true);
        corsiView.setCellFactory(TextFieldListCell.forListView());
        corsiView.setOnMouseClicked(e -> {
            corsiView.edit(corsiView.getSelectionModel().getSelectedIndex());
        });
        corsiView.setOnEditCommit(e -> {
            String nuovo = e.getNewValue() == null ? "" : e.getNewValue();
            if (!nuovo.isEmpty() && !d.getCorsiSostenuti().contains(nuovo)) {
                model.getElenco().modificaCorsoDocente(d, nuovo, e.getIndex());
            }
            corsiLista.setAll(d.getCorsiSostenuti());
        });
        TextField nuovoCorsoField = new TextField();
        nuovoCorsoField.setPromptText("Nuovo corso");
        Button aggiungiCorsoBtn = new Button("Aggiungi");
        Button rimuoviCorsoBtn = new Button("Rimuovi selezionato");

        aggiungiCorsoBtn.disableProperty().bind(nuovoCorsoField.textProperty().isEmpty());
        rimuoviCorsoBtn.disableProperty().bind(corsiView.getSelectionModel().selectedItemProperty().isNull());

        aggiungiCorsoBtn.setOnAction(e -> {
            model.getElenco().aggiungiCorsoDocente(d, nuovoCorsoField.getText().trim());
            corsiLista.setAll(d.getCorsiSostenuti());
            nuovoCorsoField.clear();
        });

        rimuoviCorsoBtn.setOnAction(e -> {
            model.getElenco().rimuoviCorsoDocente(d, corsiView.getSelectionModel().getSelectedItem());
            corsiLista.setAll(d.getCorsiSostenuti());
        });
        // ----------------------

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        double larghezzaCampo = 360;
        ColumnConstraints colLabel = new ColumnConstraints(130);
        ColumnConstraints colInput = new ColumnConstraints(larghezzaCampo);
        colInput.setFillWidth(true);
        griglia.getColumnConstraints().addAll(colLabel, colInput);
        griglia.addRow(0, new Label("Nome"), nomeField);
        griglia.addRow(1, new Label("Cognome"), cognomeField);
        griglia.addRow(2, new Label("Email"), emailField);
        griglia.addRow(3, new Label("Dipartimento"), dipartimentoField);
        griglia.addRow(4, new Label("Corsi sostenuti"),
                new VBox(5, corsiView, new HBox(5, nuovoCorsoField, aggiungiCorsoBtn), rimuoviCorsoBtn));
        dialog.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(salva, ButtonType.CANCEL);

        Node salvaBtn = dialog.getDialogPane().lookupButton(salva);
        salvaBtn.disableProperty().bind(
            nomeField.textProperty().isEmpty()
            .or(cognomeField.textProperty().isEmpty())
            .or(dipartimentoField.textProperty().isEmpty()));

        AlertHelper.applicaStileDialog(dialog, "Modifica Docente", "");
        dialog.showAndWait().ifPresent(risposta -> {
            if (risposta == salva) {
                try {
                    model.modifica(d,
                        nomeField.getText().trim(),
                        cognomeField.getText().trim(),
                        dipartimentoField.getText().trim());
                } catch (DatabaseException ex) {
                    AlertHelper.mostra("Docente già presente", "Docente già presente", ex.getMessage());
                }
                tableFilterResult.refresh();
            }
        });
    }
}