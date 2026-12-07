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

/**
 * @author sebastiano
 */
public class DocenteController implements Initializable {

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
    private TextField filterDipartimentoField;
    @FXML
    private Button resetSearchButton;
    @FXML
    private Button cercaButton;
    @FXML
    private Label avvisiDisplay;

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
        azioniClm.setCellFactory(col -> new TableCell<Docente, Void>() {   // con Java 8 il diamond <> non è ammesso qui
            private final Button modificaBtn = new Button("Modifica");
            private final Button eliminaBtn = new Button("Elimina");
            private final HBox box = new HBox(8, modificaBtn, eliminaBtn);

            {   // inizializzatore: eseguito una volta per cella
                box.setAlignment(Pos.CENTER);
                modificaBtn.setOnAction(e -> apriDialogModifica(getTableView().getItems().get(getIndex())));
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
                            model.rimuovi(d);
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
                    // mostrare "Docente già presente" nella barra notifiche
                }
            } catch (RuntimeException ex) {   // DatabaseException è unchecked
                 ex.printStackTrace();
            }
        });
        
        cercaButton.textProperty().bind(
        Bindings.when(filterCognomeField.textProperty().isNotEmpty()
                  .or(filterDipartimentoField.textProperty().isNotEmpty()))
                    .then("Cerca")
                    .otherwise("Scarica Elenco completo"));
        
        
        
        cercaButton.setOnAction(e -> {
            String cognome = filterCognomeField.getText();
            String email = filterDipartimentoField.getText();
            DocenteCercaService service = new DocenteCercaService(model,cognome,email);
            service.start();
            ///mentre il thread scarica, mostro lo stato sullo schermo in basso usando il costrutto when
            avvisiDisplay.textProperty().bind(Bindings.when(service.runningProperty()).then("Scaricando dal database").otherwise("Elenco disponibile"));
        });
        /*
        ACTION CHE INTERCETTANO CAMBIAMENTI
        filterCognomeField.setOnKeyReleased(e -> {
            String cognome = filterCognomeField.getText();
            String email = filterDipartimentoField.getText();   // è il campo "Email": nel FXML ha ancora fx:id filterDipartimentoField
            if (StringUtils.isBlank(cognome) && StringUtils.isBlank(email)) {
                //Campi vuoti -> scarica tutto
                model.getLista().setAll(model.getElenco().getElementiTutti());
            } else {
                model.getLista().setAll(model.getElenco().cerca(cognome, email));
            }
        });
        filterDipartimentoField.setOnKeyReleased(e -> {
            String cognome = filterCognomeField.getText();
            String email = filterDipartimentoField.getText();   // è il campo "Email": nel FXML ha ancora fx:id filterDipartimentoField
            if (StringUtils.isBlank(cognome) && StringUtils.isBlank(email)) {
                //Campi vuoti -> scarica tutto
                model.getLista().setAll(model.getElenco().getElementiTutti());
            } else {
                model.getLista().setAll(model.getElenco().cerca(cognome, email));
            }
        });*/
        
        resetSearchButton.setOnAction(e->{
            filterCognomeField.clear();
            filterDipartimentoField.clear();
            model.getLista().clear();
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

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        griglia.addRow(0, new Label("Nome"), nomeField);
        griglia.addRow(1, new Label("Cognome"), cognomeField);
        griglia.addRow(2, new Label("Email"), emailField);
        griglia.addRow(3, new Label("Dipartimento"), dipartimentoField);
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
                //modifica nel database e in locale
                model.getElenco().modificaDocente(d,
                        nomeField.getText().trim(),
                        cognomeField.getText().trim(),
                        dipartimentoField.getText().trim());
                //aggiorna nella lista osservabil
                tableFilterResult.refresh();
            }
    });
}
    
}