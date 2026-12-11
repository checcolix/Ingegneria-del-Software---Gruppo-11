package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import it.unisa.diem.softeng.gruppo11.persone.*;
import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import javafx.scene.control.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RegistrazioneLoginController implements Initializable {

    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    private OperatoreModel model;

    @FXML private TextField emailLogin;
    @FXML private TextField passwordLogin;
    @FXML private Button loginBtn;
    @FXML private TextField nameRegister;
    @FXML private TextField surnameRegister;
    @FXML private TextField emailRegister;
    @FXML private TextField passwordRegister;
    @FXML private Button registerBtn;
    @FXML private AulaModel aulaModel;
    @FXML private DocenteModel docenteModel;
    @FXML private OperatoreModel operatoreModel;
    @FXML private PrenotazioneModel prenotazioneModel;
    @FXML
    private ProgressIndicator progressIndicator;

    // NESSUN costruttore: va bene quello di default

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // qui il model è ancora null: solo binding/grafica
        registerBtn.disableProperty().bind(nameRegister.textProperty().isEmpty()
                .or(surnameRegister.textProperty().isEmpty())
                .or(emailRegister.textProperty().isEmpty())
                .or(passwordRegister.textProperty().isEmpty()));

        loginBtn.disableProperty().bind(emailLogin.textProperty().isEmpty()
                .or(passwordLogin.textProperty().isEmpty()));

        registerBtn.setOnAction(e -> lanciaRegistrazioneService(nameRegister.getText(),surnameRegister.getText(),emailRegister.getText(),passwordRegister.getText()));

        loginBtn.setOnAction(e -> lanciaLoginService(emailLogin.getText(), passwordLogin.getText()));
    }
    
    private void lanciaRegistrazioneService(String nome, String cognome, String email, String password) {
        // 1. Controllo email PRIMA di creare il service e modificare i binding
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            AlertHelper.mostra("Email non valida", "Formato email errato",
                    "Inserisci un indirizzo email valido (es. nome@dominio.it).");
            return;
        }

        RegistrazioneService service = new RegistrazioneService(model, nome, cognome, email.trim(), password);

        progressIndicator.visibleProperty().unbind();
        progressIndicator.visibleProperty().bind(service.runningProperty());
        registerBtn.disableProperty().unbind();
        registerBtn.disableProperty().bind(service.runningProperty());

        service.setOnSucceeded(e -> {
            Operatore nuovoOperatore = service.getValue();

            nameRegister.clear();
            surnameRegister.clear();
            emailRegister.clear();
            passwordRegister.clear();
            ripristinaBindRegistrazione();

            Alert alert = AlertHelper.mostra(Alert.AlertType.INFORMATION, "Registrazione completata",
                    "Utente registrato", "La registrazione è avvenuta con successo. Accesso in corso...", 3);

            // Il cerchio gira finché l'alert è visibile
            progressIndicator.visibleProperty().unbind();
            progressIndicator.visibleProperty().bind(alert.showingProperty());

            // Scatta ESATTAMENTE quando l'alert viene chiuso (da OK o dal timer)
            alert.setOnHidden(ev -> {
                progressIndicator.visibleProperty().unbind();
                progressIndicator.setVisible(false);
                apriHome(nuovoOperatore); // oppure lanciaLoginService(email.trim(), password);
            });
    });

        service.setOnFailed(ev -> {
            ripristinaBindRegistrazione();
            Throwable ex = service.getException();
            if (ex instanceof IllegalArgumentException) {              // email già registrata (FI4.2)
                AlertHelper.mostra("Email già in uso", "Operatore già presente",
                        "Esiste già un operatore registrato con questa email.");
            } else {
                ex.printStackTrace();
                AlertHelper.mostra("Errore", "Errore nel salvataggio su database", ex.getMessage());
            }
        });

        service.start();
    }

    private void ripristinaBindRegistrazione() {
        registerBtn.disableProperty().unbind();
        registerBtn.disableProperty().bind(nameRegister.textProperty().isEmpty()
                .or(surnameRegister.textProperty().isEmpty())
                .or(emailRegister.textProperty().isEmpty())
                .or(passwordRegister.textProperty().isEmpty()));
    }
    
    
    private void lanciaLoginService(String mail, String password) {
    LoginService service = new LoginService(model, mail, password);

    progressIndicator.visibleProperty().unbind();
    progressIndicator.visibleProperty().bind(service.runningProperty());
    loginBtn.disableProperty().unbind();
    loginBtn.disableProperty().bind(service.runningProperty());
    
    service.setOnSucceeded(e -> {
        loginBtn.disableProperty().unbind();
        loginBtn.setDisable(false);

        Operatore operatore = service.getValue();     // l'operatore di sessione nasce qui
        if (operatore != null) {                      // credenziali corrette
            apriHome(operatore);                      // lo passo alla home
            try {
                operatoreModel.getElenco().aggiungi(operatore);
            } catch (DatabaseException ex) {
                //la cattura di questa eccezione non comporta problemi di esecuzione;
            }
        } else {                                      // email o password errati
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Accesso negato");
            a.setHeaderText("Errore");
            a.setContentText("Email o password errati");
            a.showAndWait();
            passwordLogin.clear();
            
        }
    });

    service.setOnFailed(ev -> {
        loginBtn.disableProperty().unbind();
        loginBtn.setDisable(false);
        service.getException().printStackTrace();
        new Alert(Alert.AlertType.ERROR, "Errore di connessione al database").showAndWait();
    });

    service.start();
    }
    
   private void apriHome(Operatore op) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Home.fxml"));
        Parent root = loader.load();
        HomeController homeController = loader.getController();
        homeController.initModel(aulaModel, docenteModel, prenotazioneModel, model, op);

        Stage stage = (Stage) loginBtn.getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.setMaximized(true);
        stage.setTitle("Home");
    } catch (IOException ex) {
        ex.printStackTrace();
        new Alert(Alert.AlertType.ERROR, "Impossibile aprire la Home").showAndWait();
    }
}
    
    /**
     * @brief Associa il Model degli operatori al controller
     * @pre il metodo non è già stato invocato
     */
    public void initModel(OperatoreModel model, AulaModel am, DocenteModel dm, PrenotazioneModel pm, OperatoreModel om) {
        if (this.model != null) throw new IllegalStateException("Model già inizializzato");
        this.model = model;
        this.aulaModel = am;
        this.docenteModel = dm;
        this.prenotazioneModel = pm;
        this.operatoreModel = om;
        lanciaLoginService("admin@gmail.com","Admin@12345"); //da eliminare 
    }
}
