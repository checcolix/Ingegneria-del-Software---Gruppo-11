package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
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
import javafx.scene.control.Alert;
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
    private AulaModel aulaModel;
    private DocenteModel docenteModel;
    private PrenotazioneModel prenotazioneModel;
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

        registerBtn.setOnAction(e -> {
            // quando l'utente clicca, initModel è già stato chiamato: model non è null
            String passwordHashata = Password.hash(passwordRegister.getText())
                                             .addRandomSalt(16)
                                             .with(ARGON2)
                                             .getResult();

            Operatore op = new Operatore(nameRegister.getText(), surnameRegister.getText(),
                                         emailRegister.getText(), passwordHashata);
            try {
                model.getElenco().aggiungi(op);
            } catch (DatabaseException ex) {
                AlertHelper.mostra("Operatore già presente", "Operatore già presente", "Esiste già un'operatore con token_account " + op.getTokenAccount() + ".");
            }
        });

        loginBtn.setOnAction(e -> lanciaLoginService(emailLogin.getText(), passwordLogin.getText()));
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
    
    private void apriHome(Operatore op){
        try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Home.fxml"));
        Parent root = loader.load();
        HomeController homeController = loader.getController();
        homeController.initModel(aulaModel, docenteModel, prenotazioneModel,model,op);

        Stage stage = (Stage) loginBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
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
    public void initModel(OperatoreModel model, AulaModel am, DocenteModel dm, PrenotazioneModel pm) {
        if (this.model != null) throw new IllegalStateException("Model già inizializzato");
        this.model = model;
        this.aulaModel = am;
        this.docenteModel = dm;
        this.prenotazioneModel = pm;
    }
}