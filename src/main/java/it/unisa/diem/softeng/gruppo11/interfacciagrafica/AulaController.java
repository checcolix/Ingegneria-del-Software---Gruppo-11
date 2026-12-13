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
 * FXML Controller class
 *
 * @author francesco bonito, sebastiano centore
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
     * Initializes the controller class.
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
        createAulaPianoField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("([1-9]\\d*)?") ? c : null));
    }

    public void initModel(AulaModel model, PrenotazioneModel prenotazioneModel) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        this.prenotazioneModel = prenotazioneModel;
        tableFilterResult.setItems(model.getLista());
    }

    public void lanciaCercaService(String codice, String nome, Integer capienza, Boolean elettrificata) {
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new AulaCercaService(model, codice, nome, capienza, elettrificata);
        serviceAttivo.start();
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
    }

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

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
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
            edificioField.textProperty().isEmpty()
            .or(capienzaField.textProperty().isEmpty())
            .or(nomeField.textProperty().isEmpty()));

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