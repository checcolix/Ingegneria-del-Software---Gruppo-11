package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import javafx.beans.binding.*;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.layout.*;

/**
 * @author sebastiano
 */
public class DocenteController implements Initializable {
    /** Mantiene il riferimento all'ultima ricerca avviata per poterla 
     * interrompere se ne parte una nuova o al reset
    */
    private DocenteCercaService serviceAttivo; 
    private DocenteModel model;
    private PrenotazioneModel prenotazioneModel;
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
        //----------//
        azioniClm.setCellFactory(col -> new TableCell<Docente, Void>() {
            private final Button modificaBtn = new Button("Modifica");
            private final Button eliminaBtn = new Button("Elimina");
            private final Button infoBtn = new Button("ⓘ");
            private final HBox box = new HBox(8, infoBtn, modificaBtn, eliminaBtn);

            {   // inizializzatore: eseguito una volta per cella
                infoBtn.setTooltip(new Tooltip("Mostra i dati e i corsi del docente"));
                box.setAlignment(Pos.CENTER);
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
                    ///Ottiene il docente selezionato
                    Docente d = getTableView().getItems().get(getIndex());
                    ///lancia la finestra per chiedere conferma
                    ///Alert javaFX
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());   // la finestra resta legata a quella principale
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare il docente " + d.getNome() + " " + d.getCognome() + "?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    conferma.showAndWait().ifPresent(risposta -> {
                        if (risposta == elimina) {
                            try {
                                model.rimuovi(d);
                                 List<Prenotazione> prenotazioniDocente=prenotazioneModel.getElenco().cerca(null, d.getEmail(), null, null, LocalDateTime.now(), null, null);
                                 for(Prenotazione p:prenotazioniDocente){
                                     prenotazioneModel.getElenco().elimina(p);
                                 }
                            } catch (DatabaseException ex) {
                                AlertHelper.mostra("Docente già presente", "Docente già presente", ex.getMessage());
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
        //----------//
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
        
        cercaButton.textProperty().bind(
        Bindings.when(filterCognomeField.textProperty().isNotEmpty()
                  .or(filterDipartimentoField.textProperty().isNotEmpty()).or(filterEmailField.textProperty().isNotEmpty()))
                    .then("Cerca")
                    .otherwise("Scarica Elenco completo"));
        
        
        
        cercaButton.setOnAction(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(),filterDipartimentoField.getText());
        });
        
        //ACTION CHE INTERCETTANO CAMBIAMENTI
        filterCognomeField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(),filterDipartimentoField.getText());
        });
        filterEmailField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(),filterDipartimentoField.getText());
        });
        filterDipartimentoField.setOnKeyReleased(e -> {
            lanciaCercaService(filterCognomeField.getText(), filterEmailField.getText(),filterDipartimentoField.getText());
        });
        resetSearchButton.setOnAction(e->{
            /**
             * Ferma il caricamento in corso prima di svuotare la tabella,
             * evitando che il thread continui ad aggiungere righe dopo il reset
            */
            
            if (serviceAttivo != null) serviceAttivo.cancel();
            filterCognomeField.clear();
            filterDipartimentoField.clear();
            model.getLista().clear();
        });
        InsertCorsoButton.disableProperty().bind( Bindings.createBooleanBinding( () -> insertNewCorso.getText().isEmpty() || docentePicker.getValue() == null, insertNewCorso.textProperty(), docentePicker.valueProperty()));
        
        InsertCorsoButton.setOnAction(e->{
        
            String corso = insertNewCorso.getText();
            Docente docente = docentePicker.getValue();
            model.getElenco().aggiungiCorsoDocente(docente, corso);
            AlertHelper.mostra(Alert.AlertType.INFORMATION, "Corso aggiunto", "Al docente " + docente.getCognome() + " " + docente.getNome()+ " è stato aggiunto il corso "+ corso , "Il docente ha i seguenti corsi: " + docente.getCorsiSostenuti(), 2);
            insertNewCorso.clear();
        });
        
    }

    /**
     * @brief Associa il Model al controller e collega la tabella alla lista osservabile
     * @pre il metodo non è già stato invocato
     */
    public void initModel(DocenteModel model,PrenotazioneModel prenotazioneModel) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.prenotazioneModel= prenotazioneModel;
        tableFilterResult.setItems(model.getLista());
         //imposto il combox dei docenti
        docentePicker.setItems(model.getLista());
    }

    public void lanciaCercaService(String cognome, String email, String dipartimento) {
        /** Interrompe l'eventuale ricerca precedente ancora 
             * in corso per evitare sovrapposizioni e duplicati nella tabella
        */
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new DocenteCercaService(model, cognome, email,dipartimento);
        serviceAttivo.start();
        ///mentre il thread scarica, mostro lo stato sullo schermo in basso usando il costrutto when
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
        
    }
    
    private void apriDialogModifica(Docente d) {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.initOwner(tableFilterResult.getScene().getWindow());
    dialog.setTitle("Modifica docente");
    dialog.setHeaderText("Modifica i dati del docente");

    TextField nomeField = new TextField(d.getNome());
    TextField cognomeField = new TextField(d.getCognome());
    TextField emailField = new TextField(d.getEmail());
    emailField.setDisable(true);                       // l'email è l'identificativo: non si modifica
    TextField dipartimentoField = new TextField(d.getDipartimento());

    // --- gestione corsi ---
    ObservableList<String> corsiLista = FXCollections.observableArrayList();
    if (d.getCorsiSostenuti() != null) corsiLista.setAll(d.getCorsiSostenuti());
    ListView<String> corsiView = new ListView<>(corsiLista);
    corsiView.setPrefHeight(100);
    corsiView.setEditable(true);
    corsiView.setCellFactory(TextFieldListCell.forListView());
    corsiView.setOnMouseClicked(e->{
    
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

    dialog.showAndWait().ifPresent(risposta -> {
        if (risposta == salva) {
            try {
                //modifica nel database e in locale
                model.getElenco().modificaDocente(d,
                        nomeField.getText().trim(),
                        cognomeField.getText().trim(),
                        dipartimentoField.getText().trim());
            } catch (DatabaseException ex) {
                AlertHelper.mostra("Docente già presente", "Docente già presente", ex.getMessage());
            }
            //aggiorna nella lista osservabil
            tableFilterResult.refresh();
        }
    });
}
    
}