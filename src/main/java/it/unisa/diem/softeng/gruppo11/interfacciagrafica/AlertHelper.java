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
        alert.setHeaderText(intestazione);
        alert.setContentText(contenuto);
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