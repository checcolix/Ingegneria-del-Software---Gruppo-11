/**
 * @file RegistrazioneLoginController.java
 * @brief Definisce il controller JavaFX per la schermata di autenticazione e registrazione.
 *
 * Questo file contiene l'implementazione della classe RegistrazioneLoginController,
 * responsabile della gestione dei moduli di login e registrazione degli operatori,
 * della validazione dei dati inseriti, dell'esecuzione asincrona delle operazioni
 * di accesso e creazione account e della transizione verso la schermata Home.
 *
 * @author Sebastiano Centore
 * @date 30 November 2026
 * @version 1.1
 */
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

/**
 * @brief Controller FXML per la vista di registrazione e login degli operatori.
 *
 * La classe RegistrazioneLoginController implementa Initializable e gestisce
 * l'interfaccia iniziale dell'applicazione: configura i binding di abilitazione
 * dei pulsanti di login e registrazione, avvia in background i servizi
 * LoginService e RegistrazioneService mostrando un indicatore di caricamento,
 * gestisce gli esiti e gli eventuali errori di validazione o persistenza e
 * carica la vista principale Home.fxml ad autenticazione avvenuta.
 *
 * @see Initializable
 * @see OperatoreModel
 * @see LoginService
 * @see RegistrazioneService
 * @see HomeController
 * @see Operatore
 */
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

    /**
     * @brief Inizializza i binding grafici e i listener dei pulsanti di login e registrazione.
     *
     * Configura il binding reattivo per mantenere disabilitati i pulsanti di
     * registrazione e accesso finché tutti i rispettivi campi obbligatori non
     * risultano valorizzati, e associa le azioni di clic all'avvio dei servizi
     * asincroni di registrazione e login. In questa fase i model non sono ancora
     * stati iniettati.
     *
     * @pre  Tutti i componenti annotati con @FXML sono stati iniettati correttamente dal FXMLLoader.
     * @param[in] location  posizione utilizzata per risolvere i percorsi relativi dell'oggetto radice, oppure null se non nota
     * @param[in] resources risorse utilizzate per localizzare l'oggetto radice, oppure null se non localizzato
     * @post I binding di abilitazione dei pulsanti e i relativi gestori di evento risultano attivi.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        registerBtn.disableProperty().bind(nameRegister.textProperty().isEmpty()
                .or(surnameRegister.textProperty().isEmpty())
                .or(emailRegister.textProperty().isEmpty())
                .or(passwordRegister.textProperty().isEmpty()));

        loginBtn.disableProperty().bind(emailLogin.textProperty().isEmpty()
                .or(passwordLogin.textProperty().isEmpty()));

        registerBtn.setOnAction(e -> lanciaRegistrazioneService(nameRegister.getText(), surnameRegister.getText(), emailRegister.getText(), passwordRegister.getText()));

        loginBtn.setOnAction(e -> lanciaLoginService(emailLogin.getText(), passwordLogin.getText()));
    }

    /**
     * @brief Valida i dati inseriti e avvia in background il servizio di registrazione di un nuovo operatore.
     *
     * Verifica preliminarmente il formato sintattico dell'indirizzo email e della password; in caso
     * di formato non valido mostra un avviso e interrompe l'operazione. Altrimenti
     * istanzia e avvia RegistrazioneService, collegando l'indicatore di avanzamento
     * e lo stato di disabilitazione del pulsante di registrazione all'esecuzione del task.
     * Al completamento svuota i campi del modulo, mostra una conferma temporizzata e
     * apre la schermata Home; in caso di fallimento segnala l'eventuale duplicazione
     * dell'email o errori del database.
     *
     * @pre  model e tutti i controlli FXML del modulo di registrazione sono inizializzati.
     * @param[in] nome     nome del nuovo operatore
     * @param[in] cognome  cognome del nuovo operatore
     * @param[in] email    indirizzo email istituzionale o personale da registrare
     * @param[in] password password in chiaro scelta dall'operatore
     * @post Se l'email è sintatticamente valida, viene avviato RegistrazioneService in background
     *       e l'interfaccia riflette lo stato dell'operazione fino al suo completamento.
     */
    private void lanciaRegistrazioneService(String nome, String cognome, String email, String password) {
        // Controllo email PRIMA di creare il service e modificare i binding
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            AlertHelper.mostra("Email non valida", "Formato email errato",
                    "Inserisci un indirizzo email valido (es. nome@dominio.it).");
            return;
        }
        if (!password.matches("^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9\\s])\\S{8,}$")) {
            AlertHelper.mostra("Password non valida", "Formato password errato",
                    "La password deve avere almeno 8 caratteri (senza spazi) e contenere almeno una lettera maiuscola, un numero e un carattere speciale.");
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
                apriHome(nuovoOperatore);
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

    /**
     * @brief Ripristina il binding standard di abilitazione sul pulsante di registrazione.
     *
     * Rimuove il binding temporaneo legato allo stato di esecuzione del servizio
     * asincrono e ricollega disableProperty di registerBtn al controllo di riempimento
     * dei campi nome, cognome, email e password.
     *
     * @pre  registerBtn e tutti i TextField del modulo di registrazione non sono null.
     * @post registerBtn risulta abilitato se e solo se tutti i campi di registrazione sono non vuoti.
     */
    private void ripristinaBindRegistrazione() {
        registerBtn.disableProperty().unbind();
        registerBtn.disableProperty().bind(nameRegister.textProperty().isEmpty()
                .or(surnameRegister.textProperty().isEmpty())
                .or(emailRegister.textProperty().isEmpty())
                .or(passwordRegister.textProperty().isEmpty()));
    }

    /**
     * @brief Avvia in background il servizio di verifica delle credenziali per l'accesso.
     *
     * Istanzia e avvia LoginService associando la visibilità di progressIndicator
     * e la disabilitazione di loginBtn all'esecuzione del task. In caso di successo
     * e credenziali valide apre la schermata Home passando l'operatore autenticato
     * e lo registra nell'elenco locale; se le credenziali sono errate mostra un messaggio
     * di errore e svuota il campo password.
     *
     * @pre  model, operatoreModel e i controlli FXML di login sono inizializzati.
     * @param[in] mail     indirizzo email inserito dall'utente
     * @param[in] password password in chiaro inserita dall'utente
     * @post Viene avviato LoginService in background e gestito l'esito dell'autenticazione sulla UI.
     */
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
                    // la cattura di questa eccezione non comporta problemi di esecuzione
                }
            } else {                                      // email o password errati
                AlertHelper.mostra(Alert.AlertType.ERROR, "Accesso negato", "Errore", "Email o password errati");
                passwordLogin.clear();
            }
        });

        service.setOnFailed(ev -> {
            loginBtn.disableProperty().unbind();
            loginBtn.setDisable(false);
            service.getException().printStackTrace();
            AlertHelper.mostra(Alert.AlertType.ERROR, "Errore", "Errore di connessione", "Errore di connessione al database");
        });

        service.start();
    }

    /**
     * @brief Carica la vista principale Home.fxml e vi trasferisce la sessione dell'operatore.
     *
     * Carica la gerarchia grafica da Home.fxml tramite FXMLLoader, recupera il
     * relativo HomeController, lo inizializza con tutti i model applicativi e
     * l'operatore autenticato, quindi sostituisce la radice della scena corrente
     * massimizzando la finestra.
     *
     * @pre  op non è null; loginBtn appartiene a una Scene attiva; tutti i model sono inizializzati.
     * @param[in] op operatore autenticato da passare a HomeController
     * @post La finestra corrente visualizza Home.fxml massimizzata con titolo "Home" e controller inizializzato.
     */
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
            AlertHelper.mostra(Alert.AlertType.ERROR, "Errore", "Errore di caricamento", "Impossibile aprire la Home");         }
    }

    /**
     * @brief Associa i model applicativi al controller di registrazione e login.
     *
     * Memorizza i riferimenti ai model di operatori, aule, docenti e prenotazioni
     * necessari per gestire l'autenticazione e inizializzare successivamente
     * HomeController. Può essere invocato una sola volta durante il ciclo di vita
     * del controller.
     *
     * @pre  Il metodo non è già stato invocato (this.model == null) e i model passati non sono null.
     * @param[in] model modello principale degli operatori
     * @param[in] am    modello dati delle aule
     * @param[in] dm    modello dati dei docenti
     * @param[in] pm    modello dati delle prenotazioni
     * @param[in] om    modello dati degli operatori da inoltrare alla vista Home
     * @post Tutti i riferimenti ai model sono memorizzati nel controller.
     * @throws IllegalStateException se il model è già stato inizializzato in precedenza
     */
    public void initModel(OperatoreModel model, AulaModel am, DocenteModel dm, PrenotazioneModel pm, OperatoreModel om) {
        if (this.model != null) throw new IllegalStateException("Model già inizializzato");
        this.model = model;
        this.aulaModel = am;
        this.docenteModel = dm;
        this.prenotazioneModel = pm;
        this.operatoreModel = om;
    }
}