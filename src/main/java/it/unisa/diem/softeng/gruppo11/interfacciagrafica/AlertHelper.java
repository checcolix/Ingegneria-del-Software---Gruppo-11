/**
 * @file AlertHelper.java
 * @brief Definizione della classe AlertHelper
 *
 * Questa classe raccoglie metodi statici di utilità per mostrare finestre di dialogo
 * (Alert JavaFX) ripetute nei controller dell'interfaccia grafica.
 *
 * @author Sebastiano Centore
 * @date 8 December 2026
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import java.util.*;

import javafx.animation.*;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.util.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;

/**
 * @brief Classe di utilità per la creazione e la visualizzazione di Alert.
 *
 * La classe contiene solo metodi statici e non può essere istanziata.
 */
public class AlertHelper {

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe di utilità.
     */
    private AlertHelper() {
    }

    /**
     * @brief Collega l'Alert alla finestra principale attiva.
     *
     * Recupera lo Stage principale attualmente visualizzato e lo imposta come owner
     * dell'Alert in modalità WINDOW_MODAL, evitando che in modalità Full Screen
     * la finestra di dialogo venga aperta su uno spazio desktop separato.
     *
     * @param[in] alert L'istanza di Alert da collegare alla finestra attiva.
     *
     * @pre  alert non è null.
     * @post Se esiste uno Stage visibile, viene impostato come owner dell'Alert
     *       con modalità Modality.WINDOW_MODAL.
     */
    private static void collegaAFinestraAttiva(Alert alert) {
        @SuppressWarnings("deprecation")
        Iterator<Window> it = Window.impl_getWindows();
        while (it.hasNext()) {
            Window w = it.next();
            if (w.isShowing() && w instanceof Stage) {
                alert.initOwner(w);
                alert.initModality(Modality.WINDOW_MODAL);
                break;
            }
        }
    }

    private static void applicaStile(Alert alert, String titolo, String intestazione, String contenuto) {
        alert.initStyle(StageStyle.TRANSPARENT);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getScene().setFill(Color.TRANSPARENT);
        dialogPane.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; "
                + "-fx-border-color: #CBD5E1; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 0;");

        // --- BARRA SUPERIORE BLU (#0B2240) ---
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 14, 10, 14));
        topBar.setStyle("-fx-background-color: #0B2240; -fx-background-radius: 9 9 0 0;");

        if (AlertHelper.class.getResourceAsStream("logo_standard.png") != null) {
            ImageView logo = new ImageView(new Image(AlertHelper.class.getResourceAsStream("logo_standard.png")));
            logo.setFitWidth(24);
            logo.setFitHeight(24);
            logo.setPreserveRatio(true);
            logo.setSmooth(true);
            topBar.getChildren().add(logo);
        }

        Label titleLbl = new Label(titolo);
        titleLbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> alert.close());

        topBar.getChildren().addAll(titleLbl, spacer, closeBtn);

       // --- CORPO CENTRALE (Icona dinamica in base al tipo di Alert) ---
        StackPane iconBadge = new StackPane();
        Alert.AlertType tipo = alert.getAlertType();

        if (tipo == Alert.AlertType.INFORMATION) {
            Circle cerchioInfo = new Circle(21);
            cerchioInfo.setFill(Color.web("#1A4473"));
            Label infoLbl = new Label("i");
            infoLbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-style: italic; -fx-font-size: 22px;");
            iconBadge.getChildren().addAll(cerchioInfo, infoLbl);
        } else if (tipo == Alert.AlertType.ERROR) {
            Circle cerchioErr = new Circle(21);
            cerchioErr.setFill(Color.web("#DC2626"));
            Label errLbl = new Label("✕");
            errLbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 18px;");
            iconBadge.getChildren().addAll(cerchioErr, errLbl);
        } else {
            Polygon triangolo = new Polygon(22.0, 0.0, 44.0, 38.0, 0.0, 38.0);
            triangolo.setFill(Color.web("#FF8C00"));
            Label esclamativo = new Label("!");
            esclamativo.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 20px; -fx-padding: 6 0 0 0;");
            iconBadge.getChildren().addAll(triangolo, esclamativo);
        }
        
        VBox textBox = new VBox(5);
        textBox.setAlignment(Pos.CENTER_LEFT);
        if (intestazione != null && !intestazione.isEmpty()) {
            Label headLbl = new Label(intestazione);
            headLbl.setStyle("-fx-text-fill: #0B2240; -fx-font-weight: bold; -fx-font-size: 17px;");
            headLbl.setWrapText(true);
            textBox.getChildren().add(headLbl);
        }
        Label msgLbl = new Label(contenuto);
        msgLbl.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13.5px;");
        msgLbl.setWrapText(true);
        textBox.getChildren().add(msgLbl);

        HBox body = new HBox(18, iconBadge, textBox);
        body.setAlignment(Pos.CENTER_LEFT);
        body.setPadding(new Insets(22, 24, 22, 24));
        body.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        // Inserisce barra + corpo sostituendo header e content standard
        dialogPane.setHeader(topBar);
        dialogPane.setContent(body);

        // --- PULSANTI IN BASSO ---
        Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 0 0 9 9; -fx-padding: 10 18 10 18;");
        }
        for (ButtonType bt : dialogPane.getButtonTypes()) {
            Node btn = dialogPane.lookupButton(bt);
            if (bt.getButtonData() == ButtonBar.ButtonData.OK_DONE || bt == ButtonType.YES) {
                btn.setStyle("-fx-background-color: #0B2240; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                        + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 26 7 26; -fx-cursor: hand;");
            } else {
                btn.setStyle("-fx-background-color: #64748B; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                        + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 20 7 20; -fx-cursor: hand;");
            }
        }
    }

    /**
     * @brief Applica lo stile a qualsiasi Dialog o Alert con contenuto personalizzato
     *        (es. Modifica prenotazione, Elimina prenotazione, Modifica account).
     */
/**
     * @brief Applica lo stile Prototipo 1 a qualsiasi Dialog o Alert (Modifica, Eliminazione, Account, Logout)
     *        in tutte le classi dell'applicazione.
     */
    public static void applicaStileDialog(Dialog<?> dialog, String titolo, String sottotitolo) {
        try {
            dialog.initStyle(StageStyle.TRANSPARENT);
        } catch (IllegalStateException ignored) {
            // Se lo Stage è già stato inizializzato
        }

        // Collega alla finestra principale attiva se non ha già un owner
        if (dialog.getOwner() == null) {
            @SuppressWarnings("deprecation")
            Iterator<Window> it = Window.impl_getWindows();
            while (it.hasNext()) {
                Window w = it.next();
                if (w.isShowing() && w instanceof Stage) {
                    dialog.initOwner(w);
                    dialog.initModality(Modality.WINDOW_MODAL);
                    break;
                }
            }
        }

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setMinWidth(580);
        dialogPane.setPrefWidth(580);
        dialogPane.setMaxWidth(640);
        dialogPane.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; "
                + "-fx-border-color: #CBD5E1; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 0;");

        // --- BARRA SUPERIORE BLU (#0B2240) ---
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 14, 10, 14));
        topBar.setStyle("-fx-background-color: #0B2240; -fx-background-radius: 9 9 0 0;");

        if (AlertHelper.class.getResourceAsStream("logo_standard.png") != null) {
            ImageView logo = new ImageView(new Image(AlertHelper.class.getResourceAsStream("logo_standard.png")));
            logo.setFitWidth(24);
            logo.setFitHeight(24);
            logo.setPreserveRatio(true);
            topBar.getChildren().add(logo);
        }

        Label titleLbl = new Label(titolo);
        titleLbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> dialog.close());

        topBar.getChildren().addAll(titleLbl, spacer, closeBtn);

        // --- CONTENUTO ESISTENTE ---
        Node contenutoOriginale = dialogPane.getContent();
        String testoContenuto = dialogPane.getContentText();

        VBox bodyWrapper = new VBox(12);
        bodyWrapper.setPadding(new Insets(18, 22, 18, 22));
        bodyWrapper.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        if (sottotitolo != null && !sottotitolo.isEmpty()) {
            Label subLbl = new Label(sottotitolo);
            subLbl.setStyle("-fx-text-fill: #0B2240; -fx-font-weight: bold; -fx-font-size: 16px;");
            subLbl.setWrapText(true);
            bodyWrapper.getChildren().add(subLbl);
        }

        if (contenutoOriginale != null) {
            bodyWrapper.getChildren().add(contenutoOriginale);
        } else if (testoContenuto != null && !testoContenuto.isEmpty()) {
            Label msgLbl = new Label(testoContenuto);
            msgLbl.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13.5px;");
            msgLbl.setWrapText(true);
            bodyWrapper.getChildren().add(msgLbl);
        }

        dialogPane.setHeader(topBar);
        dialogPane.setContent(bodyWrapper);

        // Adatta sempre la finestra trasparente se il contenuto interno cambia altezza (es. apertura ComboBox)
        dialogPane.heightProperty().addListener((obs, oldH, newH) -> {
            if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() != null) {
                dialogPane.getScene().getWindow().sizeToScene();
            }
        });

        // Applica trasparenza Scene e stile pulsanti al momento esatto dell'apertura
        dialog.setOnShowing(e -> {
            if (dialogPane.getScene() != null) {
                dialogPane.getScene().setFill(Color.TRANSPARENT);
            }
            Node buttonBar = dialogPane.lookup(".button-bar");
            if (buttonBar != null) {
                buttonBar.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 0 0 9 9; -fx-padding: 10 18 12 18;");
            }
            for (ButtonType bt : dialogPane.getButtonTypes()) {
                Node btn = dialogPane.lookupButton(bt);
                ButtonBar.setButtonUniformSize(btn, false);
                String testo = bt.getText() != null ? bt.getText().toLowerCase() : "";

                if (testo.contains("elimina") && !testo.contains("tutta")) {
                    btn.setStyle("-fx-background-color: #DC2626; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 20 7 20; -fx-cursor: hand;");
                } else if (testo.contains("tutte") || testo.contains("tutta")) {
                    btn.setStyle("-fx-background-color: #FF8C00; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 18 7 18; -fx-cursor: hand;");
                } else if (bt.getButtonData() == ButtonBar.ButtonData.OK_DONE || bt == ButtonType.YES || testo.equals("salva") || testo.equals("ok")) {
                    btn.setStyle("-fx-background-color: #0B2240; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 22 7 22; -fx-cursor: hand;");
                } else {
                    btn.setStyle("-fx-background-color: #64748B; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; "
                            + "-fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 7 18 7 18; -fx-cursor: hand;");
                }
            }
            if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() != null) {
                dialogPane.getScene().getWindow().sizeToScene();
            }
        });
    }    
    /**
     * @brief Mostra un Alert e attende che l'utente lo chiuda.
     *
     * @param[in] tipo Tipo di Alert (ad esempio WARNING o INFORMATION).
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] intestazione Testo dell'intestazione.
     * @param[in] contenuto Testo del messaggio.
     *
     * @post L'Alert viene mostrato e il metodo termina quando l'utente lo chiude.
     */
    public static void mostra(Alert.AlertType tipo, String titolo, String intestazione, String contenuto) {
        Alert alert = new Alert(tipo);
        collegaAFinestraAttiva(alert);
        alert.setTitle(titolo);
        applicaStile(alert, titolo, intestazione, contenuto);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra di avviso in primo piano che si chiude automaticamente dopo un certo tempo.
     *
     * @param[in] tipo Il tipo di alert da visualizzare (es. INFORMATION, ERROR, WARNING).
     * @param[in] titolo Il titolo della finestra.
     * @param[in] intestazione Il testo dell'intestazione (header) dell'alert.
     * @param[in] contenuto Il messaggio principale da mostrare all'utente.
     * @param[in] secondi Il numero di secondi dopo i quali l'alert si chiude automaticamente.
     *
     * @pre  secondi > 0.
     * @post L'Alert viene visualizzato in primo piano e chiuso automaticamente allo scadere dei secondi indicati.
     * @return L'oggetto Alert creato e visualizzato.
     */
    public static Alert mostra(Alert.AlertType tipo, String titolo, String intestazione, String contenuto, int secondi) {
        Alert alert = new Alert(tipo);
        collegaAFinestraAttiva(alert);
        alert.setTitle(titolo);
        applicaStile(alert, titolo, intestazione, contenuto);

        // Recupera lo Stage sottostante all'alert per mantenerlo sempre in primo piano sopra le altre finestre
        Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
        alertStage.setAlwaysOnTop(true);

        PauseTransition delay = new PauseTransition(Duration.seconds(secondi));
        delay.setOnFinished(event -> {
            if (alert.isShowing()) {
                alert.close();
            }
        });

        alert.show();
        delay.play();
        return alert;
    }

    /**
     * @brief Mostra un Alert di tipo WARNING e attende che l'utente lo chiuda.
     *
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] intestazione Testo dell'intestazione.
     * @param[in] contenuto Testo del messaggio.
     *
     * @post L'Alert viene mostrato e il metodo termina quando l'utente lo chiude.
     */
    public static void mostra(String titolo, String intestazione, String contenuto) {
        mostra(Alert.AlertType.WARNING, titolo, intestazione, contenuto);
    }
}