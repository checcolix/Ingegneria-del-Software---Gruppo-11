package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.Argon2Function;
import com.password4j.Password;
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
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * @author sebastiano
 * @brief Controller della schermata principale: gestisce la barra superiore
 *        e inoltra i Model ai controller dei singoli tab
 */
public class HomeController implements Initializable {

    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    @FXML private AulaController auleController;
    @FXML private Tab auleTab;
    @FXML private DocenteController docentiController;
    @FXML private Tab prenotazioniTab;
    @FXML private PrenotazioneController prenotazioniController;
    @FXML private Tab docentiTab;
    @FXML private Button modificaAccountButton;
    @FXML private ImageView logoutButton;

    private OperatoreModel model;
    private Operatore operatoreSessione;

    private AulaModel aulaModel;
    private DocenteModel docenteModel;
    private PrenotazioneModel prenotazioneModel;

    @FXML private Label orarioCorrente;
    private Timeline orologio;
    @FXML private ImageView iconaOperatore;
    @FXML private TabPane tabPane;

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

        docentiController.initModel(docenteModel);
        auleController.initModel(aulaModel, prenotazioneModel);
        prenotazioniController.initModel(prenotazioneModel, aulaModel, docenteModel, operatoreSessione);

        if (auleTab.isSelected() && auleTab.getUserData() == null) {
            auleController.lanciaCercaService("", "", null, null);
            auleTab.setUserData(true);
        }
    }

     
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tabPane.setStyle("-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        tabPane.setTabMinWidth(400);
        tabPane.setTabMaxWidth(400);

        Runnable centraTab = () -> {
            Region headerBg = (Region) tabPane.lookup(".tab-header-background");
            if (headerBg != null) {
                headerBg.setStyle("-fx-background-color: #F1F5F9; -fx-border-width: 0;");
            }

            StackPane headerArea = (StackPane) tabPane.lookup(".tab-header-area");
            Region headersRegion = (Region) tabPane.lookup(".headers-region");
            if (headerArea != null && headersRegion != null) {
                headerArea.setStyle("-fx-padding: 8 0 0 0;");
                headersRegion.translateXProperty().bind(
                    Bindings.createDoubleBinding(
                        () -> Math.max(0, (headerArea.getWidth() - headersRegion.getWidth()) / 2.0),
                        headerArea.widthProperty(),
                        headersRegion.widthProperty()
                    )
                );
            }
        };

        if (tabPane.getSkin() != null) {
            centraTab.run();
        } else {
            tabPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
                if (newSkin != null) {
                    centraTab.run();
                }
            });
        }

        String iconaAule = "M3 5h18v11H3V5zm2 2v7h14V7H5zm-2 11h18v2H3v-2z";
        String iconaDocenti = "M12 3L1 9l11 6 9-4.91V17h2V9L12 3zm0 14c-3.3 0-10 1.7-10 5v2h20v-2c0-3.3-6.7-5-10-5z";
        String iconaPrenotazioni = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10z";

        inizializzaStileTab(auleTab, "Aule", iconaAule);
        inizializzaStileTab(docentiTab, "Docenti", iconaDocenti);
        inizializzaStileTab(prenotazioniTab, "Prenotazioni", iconaPrenotazioni);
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
        logoutButton.setOnMouseClicked(a -> logout());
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
                } else if (cambioPassword && !Password.check(vecchia, o.getPassword()).with(ARGON2)) {
                    errore = "La password attuale non è corretta.";
                } else if (cambioPassword && !nuova1.equals(nuova2)) {
                    errore = "Le due password non coincidono!";
                } else if (cambioPassword && !nuova1.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")) {
                    errore = "La password deve avere almeno 8 caratteri, una maiuscola, un numero e un carattere speciale.";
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
                            cambioPassword ? Password.hash(nuova1).addRandomSalt(16).with(ARGON2).getResult() : null);
                } catch (IllegalArgumentException ex) {
                    AlertHelper.mostra("Errore", "Email già in uso", ex.getMessage());
                } catch (DatabaseException ex) {
                    AlertHelper.mostra("Errore", "Errore nel salvataggio su database", ex.getMessage());
                }
            }
        });
    }

    private void inizializzaStileTab(Tab tab, String titolo, String svgData) {
        SVGPath icona = new SVGPath();
        icona.setContent(svgData);
        icona.setScaleX(0.75);
        icona.setScaleY(0.75);

        Label label = new Label(titolo);
        HBox contenutoTab = new HBox(8, icona, label);
        contenutoTab.setAlignment(Pos.CENTER);

        tab.setText(null);
        tab.setGraphic(contenutoTab);

        Runnable aggiorna = () -> {
            if (tab.isSelected()) {
                tab.setStyle(
                    "-fx-background-color: linear-gradient(to right, #F59E0B, #EA580C);" +
                    "-fx-background-insets: 0 6 0 6;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: #EA580C;" +
                    "-fx-border-insets: 0 6 0 6;" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 8;"
                );
                label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
                icona.setFill(Color.WHITE);
            } else {
                tab.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #F1F5F9, #E2E8F0);" +
                    "-fx-background-insets: 0 6 0 6;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: #CBD5E1;" +
                    "-fx-border-insets: 0 6 0 6;" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 8;"
                );
                label.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: normal; -fx-font-size: 13px;");
                icona.setFill(Color.web("#1E293B"));
            }
        };

        aggiorna.run();
        tab.selectedProperty().addListener((obs, oldVal, newVal) -> aggiorna.run());
    }
}