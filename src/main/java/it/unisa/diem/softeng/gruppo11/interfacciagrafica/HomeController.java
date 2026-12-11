package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.*;
import com.password4j.Password;
import com.password4j.Argon2Function;
import com.password4j.types.Argon2;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * @author sebastiano
 * @brief Controller della schermata principale: gestisce la barra superiore
 *        e inoltra i Model ai controller dei singoli tab
 */
public class HomeController implements Initializable {
    
    // [MODIFICA] Stessa configurazione Argon2 di LoginService e RegistrazioneService
    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    @FXML private AulaController auleController;
    @FXML private Tab auleTab;
    @FXML private DocenteController docentiController;
    @FXML private Tab prenotazioniTab;
    @FXML private PrenotazioneController prenotazioniController;
    @FXML private Tab docentiTab;
    @FXML private Button modificaAccountButton;
    @FXML private Button logoutButton;
    
    private OperatoreModel model;
    private Operatore operatoreSessione;
    
    private AulaModel aulaModel;
    private DocenteModel docenteModel;
    private PrenotazioneModel prenotazioneModel;
    
    @FXML private Label orarioCorrente;
    private Timeline orologio;
    @FXML private ImageView iconaOperatore;
    
    /**
     * @brief Passa i Model ai controller dei tab, anch'esso possiede il model di aula, docente e prenotazione
     *        per poter rilanciare la finestra di login in caso di logout
     */
    public void initModel(AulaModel aulaModel, DocenteModel docenteModel, PrenotazioneModel prenotazioneModel, OperatoreModel operatoreModel, Operatore operatore) {
        this.aulaModel = aulaModel;
        this.docenteModel = docenteModel;
        this.prenotazioneModel = prenotazioneModel;
        this.model = operatoreModel;
        this.operatoreSessione = operatore;
        
        docentiController.initModel(docenteModel, prenotazioneModel);
        auleController.initModel(aulaModel, prenotazioneModel);                 
        prenotazioniController.initModel(prenotazioneModel, aulaModel, docenteModel, operatoreSessione);
        
        if (auleTab.isSelected() && auleTab.getUserData() == null) {
            auleController.lanciaCercaService("", "", null, null);
            auleTab.setUserData(true);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initOrologio();
        
        docentiTab.setOnSelectionChanged(e -> {
            if (docentiTab.isSelected() && docentiTab.getUserData() == null) {
                docentiController.lanciaCercaService("", "", "");
                docentiTab.setUserData(true);
            } 
        });
        
        prenotazioniTab.setOnSelectionChanged(e -> {
            if (prenotazioniTab.isSelected() && prenotazioniTab.getUserData() == null) {
                prenotazioniController.lanciaCercaService("", "", null, "", null, null, prenotazioneModel, docenteModel, aulaModel, null);
                prenotazioniTab.setUserData(true);
            }
            
        });
        
        modificaAccountButton.setOnAction(a -> apriDialogModifica(operatoreSessione));
        
        logoutButton.setOnAction(a -> logout());
        
        iconaOperatore.setOnMouseClicked(e -> 
            AlertHelper.mostra(Alert.AlertType.INFORMATION, "Informazioni Operatore", 
                "Nome: " + operatoreSessione.getNome() + "\nCognome: " + operatoreSessione.getCognome(), 
                "Email: " + operatoreSessione.getEmail())
        );
    }
    
    private void logout() {
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION, "Vuoi uscire dall'account?",
                ButtonType.YES, ButtonType.NO);
        conferma.setTitle("Logout");
        conferma.setHeaderText(null);
        conferma.initOwner(logoutButton.getScene().getWindow());

        conferma.showAndWait().ifPresent(risposta -> {
            if (risposta == ButtonType.YES) {
                if (orologio != null) orologio.stop();
                operatoreSessione = null;
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/unisa/diem/softeng/gruppo11/interfacciagrafica/SchermataAvvio.fxml"));
                    Parent root = loader.load();
                    RegistrazioneLoginController rl = loader.getController();
                    rl.initModel(model, aulaModel, docenteModel, prenotazioneModel, model);
                    Stage stage = (Stage) logoutButton.getScene().getWindow();
                    stage.getScene().setRoot(root);
                } catch (IOException ex) {
                    AlertHelper.mostra("Errore", "Impossibile tornare al login", ex.getMessage());
                }
            }
        });
    }
    
    private void initOrologio() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        orarioCorrente.setText(LocalTime.now().format(fmt));
        orologio = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> orarioCorrente.setText(LocalTime.now().format(fmt))));
        orologio.setCycleCount(Animation.INDEFINITE);
        orologio.play();
    }
    
    private void apriDialogModifica(Operatore o) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifica Account");
        dialog.setHeaderText("Modifica i dati del tuo account");

        TextField nomeField = new TextField(o.getNome());
        TextField cognomeField = new TextField(o.getCognome());
        TextField emailField = new TextField(o.getEmail());
        PasswordField oldPasswordField = new PasswordField();
        PasswordField newPassword1Field = new PasswordField();
        PasswordField newPassword2Field = new PasswordField();
        oldPasswordField.setPromptText("Solo se vuoi cambiarla");
        newPassword1Field.setPromptText("Nuova password");
        newPassword2Field.setPromptText("Ripeti la nuova password");

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        griglia.addRow(0, new Label("Nome"), nomeField);
        griglia.addRow(1, new Label("Cognome"), cognomeField);
        griglia.addRow(2, new Label("Email"), emailField);
        griglia.addRow(3, new Label("Vecchia Password"), oldPasswordField);
        griglia.addRow(4, new Label("Nuova Password"), newPassword1Field);
        griglia.addRow(5, new Label("Ripeti Password"), newPassword2Field);
        dialog.getDialogPane().setContent(griglia);

        ButtonType salva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(salva, ButtonType.CANCEL);

        Node salvaBtn = dialog.getDialogPane().lookupButton(salva);
        salvaBtn.disableProperty().bind(Bindings.createBooleanBinding(() ->
            nomeField.getText().trim().isEmpty() ||
            cognomeField.getText().trim().isEmpty() ||
            emailField.getText().trim().isEmpty(),
            nomeField.textProperty(),
            cognomeField.textProperty(),
            emailField.textProperty()
        ));

        dialog.showAndWait().ifPresent(risposta -> {
            if (risposta == salva) {
                String email = emailField.getText().trim();
                String vecchia = oldPasswordField.getText();
                String nuova1 = newPassword1Field.getText();
                String nuova2 = newPassword2Field.getText();
                boolean cambioPassword = !vecchia.isEmpty() || !nuova1.isEmpty() || !nuova2.isEmpty();

                String errore = null;
                if (!email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
                    errore = "Formato email non valido.";
<<<<<<< HEAD
                } else if (cambioPassword && !Password.check(vecchia, o.getPassword()).with(Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID))) {
                    errore = "La password attuale non è corretta.";
                } else if (cambioPassword && !nuova1.equals(nuova2)) {
                    errore = "Le due password non coincidono!";
                } else if (cambioPassword && !nuova1.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")) {
                    errore = "La password deve avere almeno 8 caratteri, una maiuscola, un numero e un carattere speciale.";
=======
                } else if (cambioPassword) {
                    String hashAttuale = o.getPassword();
                    // [MODIFICA] Usa .with(ARGON2) invece di .withArgon2()
                    if (hashAttuale == null || !Password.check(vecchia, hashAttuale.trim()).with(ARGON2)) {
                        errore = "La password attuale non è corretta.";
                    } else if (!nuova1.equals(nuova2)) {
                        errore = "Le due password non coincidono!";
                    } else if (!nuova1.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")) {
                        errore = "La password deve avere almeno 8 caratteri, una maiuscola, un numero e un carattere speciale.";
                    }
>>>>>>> 33f8d33150fb5c28a5db94b54d8c3453727f009f
                }
                
                if (errore != null) {
                    AlertHelper.mostra("Errore", "Modifica non valida", errore);
                    return;
                }

                try {
                    model.getElenco().modificaOperatore(o,
                            nomeField.getText().trim(),
                            cognomeField.getText().trim(),
                            email.toLowerCase(),
                    AlertHelper.mostra("Errore", "Email già in uso", ex.getMessage());
                } catch (DatabaseException ex) {
                    AlertHelper.mostra("Errore", "Errore nel salvataggio su database", ex.getMessage());
                }
            }
        });
    }
}
<<<<<<< HEAD
                            cambioPassword ? Password.hash(nuova1).addRandomSalt(16).with(Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID)).getResult() : null);
                } catch (IllegalArgumentException ex) {      // email già in uso (FI4.8)
=======
                            cambioPassword ? nuova1 : null);
                    AlertHelper.mostra(Alert.AlertType.INFORMATION, "Successo", "Account aggiornato", "I dati dell'account sono stati modificati correttamente.");
                } catch (IllegalArgumentException ex) {
>>>>>>> 33f8d33150fb5c28a5db94b54d8c3453727f009f
