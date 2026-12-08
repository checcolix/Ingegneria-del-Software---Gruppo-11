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

import javafx.scene.control.Alert;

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