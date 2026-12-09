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

import javafx.animation.*;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.util.*;

/**
 * @brief Classe di utilità per la creazione e la visualizzazione di Alert.
 *
 * La classe contiene solo metodi statici e non può essere istanziata.
 */
public class AlertHelper {

    private AlertHelper() {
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
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(contenuto);
        alert.showAndWait();
    }
    /**
     * @brief Mostra una finestra di avviso in primo piano che si chiude automaticamente dopo un certo tempo.
     *
     * @param tipo         Il tipo di alert da visualizzare (es. INFORMATION, ERROR, WARNING)
     * @param titolo       Il titolo della finestra
     * @param intestazione Il testo dell'intestazione (header) dell'alert
     * @param contenuto    Il messaggio principale da mostrare all'utente
     * @param secondi      Il numero di secondi dopo i quali l'alert si chiude automaticamente
     */
    public static Alert mostra(Alert.AlertType tipo, String titolo, String intestazione, String contenuto, int secondi) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(contenuto);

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