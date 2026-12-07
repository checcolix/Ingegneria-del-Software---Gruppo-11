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
import javafx.scene.control.*;
import java.io.IOException;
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
            model.getElenco().aggiungi(op);
        });

        loginBtn.setOnAction(e -> {
            String mail = emailLogin.getText();
            String password = passwordLogin.getText();
            Operatore ottenuto = model.getElenco().scaricaOperatore(mail);
            if (ottenuto != null && Password.check(password, ottenuto.getPassword()).with(ARGON2)) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("Home.fxml"));
                    Parent root = loader.load();

                    HomeController homeController = loader.getController();
                    homeController.initModel(aulaModel, docenteModel, prenotazioneModel);

                    Stage stage = (Stage) loginBtn.getScene().getWindow();   // stessa finestra
                    stage.setScene(new Scene(root));
                    stage.setTitle("Home");
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Impossibile aprire la Home").showAndWait();
                    }
                } else {
                    Alert passwordSbagliata = new Alert(Alert.AlertType.ERROR);
                    passwordSbagliata.setTitle("Accesso negato");
                    passwordSbagliata.setHeaderText(null);
                    passwordSbagliata.setContentText("Email o password errati");
                    passwordSbagliata.showAndWait();
                    passwordLogin.clear();
                }
            
            
        });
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