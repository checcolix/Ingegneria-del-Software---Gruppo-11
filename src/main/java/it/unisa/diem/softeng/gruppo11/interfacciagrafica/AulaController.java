/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import java.net.URL;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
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
    private Label filterElettrificazione;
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
        nomeClm.setCellValueFactory(new PropertyValueFactory<>("nome")); //non esiste un campo tipologia, solo elettrificata (isElettrificata)
        elettrificataClm.setCellValueFactory(c -> {
            String testo = c.getValue().isElettrificata() ? "Sì" : "No";
            return new SimpleStringProperty(testo);
        });
        pianoClm.setCellValueFactory(new PropertyValueFactory<>("piano"));
        azioniClm.setCellFactory(col -> new TableCell<Aula, Void>() {   
            private final Button modificaBtn = new Button("Modifica");
            private final Button eliminaBtn = new Button("Elimina");
            private final HBox box = new HBox(8, modificaBtn, eliminaBtn);

            {   // inizializzatore: eseguito una volta per cella
                box.setAlignment(Pos.CENTER);
                modificaBtn.setOnAction(e -> apriDialogModifica(getTableView().getItems().get(getIndex())));
                eliminaBtn.setOnAction(e -> {
                    ///Ottiene il docente selezionato
                    Aula a = getTableView().getItems().get(getIndex());
                    ///lancia la finestra per chiedere conferma
                    ///Alert javaFX
                    Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
                    conferma.initOwner(getScene().getWindow());   // la finestra resta legata a quella principale
                    conferma.setTitle("Conferma eliminazione");
                    conferma.setHeaderText("Eliminare l'Aula " + a.getCodice() + " " + a.getNome() + "?");
                    conferma.setContentText("L'operazione non può essere annullata.");

                    ButtonType elimina = new ButtonType("Elimina", ButtonBar.ButtonData.OK_DONE);
                    ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
                    conferma.getButtonTypes().setAll(elimina, annulla);

                    conferma.showAndWait().ifPresent(risposta -> {
                        if (risposta == elimina) {
                            try {
                                model.rimuovi(a);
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
        
                
        // 1. Capienza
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

        // 2. Codice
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

        // 3. Nome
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

        // 4. Elettrificazione (CheckBox -> usa setOnAction, passa true se selezionata, false altrimenti)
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
        /*
        filterCapienzaField.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().matches("\\d*") ? c : null)); //accetta solo numeri
        //ACTION CHE INTERCETTANO CAMBIAMENTI
        filterCodiceField.setOnKeyTyped(e -> {
            Platform.runLater(() -> {
                Integer capienza = StringUtils.isBlank(filterCapienzaField.getText())
                        ? null
                        : Integer.valueOf(filterCapienzaField.getText().trim());
                lanciaCercaService(filterCodiceField.getText(), "", capienza);
            });
            
        });

        filterCapienzaField.setOnKeyTyped(e -> {
            Platform.runLater(() -> {
                Integer capienza = null;
                if (!StringUtils.isBlank(filterCapienzaField.getText())) {
                    capienza = Integer.valueOf(filterCapienzaField.getText().trim());
                }
                lanciaCercaService(filterCodiceField.getText(), "", capienza);
            });
        });
        */
        
        insertAulaButton.disableProperty().bind(
            createAulaCodiceField.textProperty().isEmpty()
            .or(createAulaNomeField.textProperty().isEmpty())
            .or(createAulaEdificioField.textProperty().isEmpty())
            //static BooleanBinding createBooleanBinding(Callable<Boolean> func, Observable... dependencies)        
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
        resetSearchButton.setOnAction(e->{
            /**
             * Ferma il caricamento in corso prima di svuotare la tabella,
             * evitando che il thread continui ad aggiungere righe dopo il reset
            */
            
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
                    .otherwise("Scarica Elenco completo"));
        
        
        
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
            
        
        
    }   
    
    public void initModel(AulaModel model) {
        if (this.model != null) {
            throw new IllegalStateException("Model già inizializzato");
        }
        this.model = model;
        tableFilterResult.setItems(model.getLista());
    }
    public void lanciaCercaService(String codice, String nome, Integer capienza, Boolean elettrificata) {
        /** Interrompe l'eventuale ricerca precedente ancora 
             * in corso per evitare sovrapposizioni e duplicati nella tabella
        */
        if (serviceAttivo != null) {
            serviceAttivo.cancel();
        }
        serviceAttivo = new AulaCercaService(model, codice, nome, capienza,elettrificata);
        serviceAttivo.start();
        ///mentre il thread scarica, mostro lo stato sullo schermo in basso usando il costrutto when
        //serviceAttivo.runningProperty()=>ReadOnlyBooleanProperty
        avvisiDisplay.textProperty().bind(Bindings.when(serviceAttivo.runningProperty()).then(serviceAttivo.messageProperty()).otherwise("Elenco disponibile"));
        //serviceAttivo.messageProperty(): proprietà osservabile dei messaggio testuale che descrive lo stato
    }
    

    
    
       private void apriDialogModifica(Aula a){
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(tableFilterResult.getScene().getWindow());
        dialog.setTitle("Modifica aula");
        dialog.setHeaderText("Modifica i dati dell' aula");

        TextField codiceField = new TextField(a.getCodice());
        TextField edificioField = new TextField(a.getEdificio());
        TextField pianoField = new TextField(String.valueOf(a.getPiano()));
        TextField capienzaField = new TextField(String.valueOf(a.getCapienza()));
        CheckBox elettrificataField = new CheckBox();
        elettrificataField.setSelected(a.isElettrificata());
        TextField nomeField = new TextField(a.getNome()); //cambiare in tipologia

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
            codiceField.textProperty().isEmpty()
            .or(edificioField.textProperty().isEmpty())
            .or(capienzaField.textProperty().isEmpty())
            .or(nomeField.textProperty().isEmpty()));
        
       // Aula a, String newNome, String newEdificio, Integer newPiano, Integer newCapienza){
                dialog.showAndWait().ifPresent(risposta -> {
            if (risposta == salva) {
                String nuovoCodice = codiceField.getText().trim();
                String nome = nomeField.getText().trim();
                String edificio = edificioField.getText().trim();
                int piano = Integer.parseInt(pianoField.getText().trim());
                int capienza = Integer.parseInt(capienzaField.getText().trim());
                boolean elettrificata = elettrificataField.isSelected();
                //se il codice non è stato modificato
                if (nuovoCodice.equals(a.getCodice())) {
                    try {
                        //fai un normale aggiornamento
                        model.getElenco().modificaAula(a, nome, edificio, piano, capienza, elettrificata);
                    } catch (DatabaseException ex) {
                        AlertHelper.mostra("Aula già presente", "Aula già presente", "Esiste già un'aula con codice " + a.getCodice() + ".");
                    }
                } else {
                    //se il codice cambia, dovendo rimanere univoco, tolgo il vecchio e metto la nuova aula se il codice non è uguale ad un altro
                    Aula nuova = new Aula(nuovoCodice, nome, edificio, piano, capienza, elettrificata, true);
                    try {
                        if (model.aggiungi(nuova)) {
                            model.rimuovi(a);
                        } else {
                            //se model.aggiungi return false, allora vuol dire che il nuovo codice va in conflitto con un altro
                            AlertHelper.mostra("Aula già presente", "Aula già presente", "Esiste già un'aula con codice " + nuovoCodice + ".");
                        }
                    } catch (DatabaseException ex) {
                        AlertHelper.mostra("Aula già presente", "Aula già presente", ex.getMessage());
                    }
                }
                tableFilterResult.refresh();
            }
    });
}
}