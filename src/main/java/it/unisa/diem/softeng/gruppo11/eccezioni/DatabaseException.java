/**
 * @file DatabaseException.java
 * @brief Definisce un'eccezione specifica per la gestione degli errori del database.
 *
 * Questo file contiene la definizione dell'eccezione checked DatabaseException,
 * utilizzata per segnalare eventuali errori o anomalie durante
 * le operazioni di comunicazione e interazione con il database.
 *
 * @author Sebastiano Centore e Francesco Bonito
 * @date 13 Dicembre 2026
 * @version 2.0
 */
package it.unisa.diem.softeng.gruppo11.eccezioni;

/**
 * @brief Rappresenta un'eccezione relativa alle operazioni sul database.
 *
 * La classe estende Exception e consente di gestire
 * errori specifici legati all'accesso e alla comunicazione
 * con il database, permettendo di associare un messaggio
 * descrittivo all'errore verificatosi.
 *
 * Fornisce due costruttori: uno senza parametri e uno che
 * consente di specificare un messaggio di dettaglio.
 *
 * @see Exception
 */
public class DatabaseException extends Exception {

    /**
     * @brief Costruisce una nuova istanza di DatabaseException senza messaggio di dettaglio.
     *
     * Inizializza l'eccezione impostando il messaggio di errore a null.
     *
     * @post Viene creata una nuova istanza di DatabaseException priva di messaggio descrittivo.
     */
    public DatabaseException() {
    }

    /**
     * @brief Costruisce una nuova istanza di DatabaseException con il messaggio di dettaglio specificato.
     *
     * Inizializza l'eccezione associandole una descrizione testuale dell'errore
     * verificatosi durante l'interazione con il database, recuperabile tramite getMessage().
     *
     * @param[in] msg messaggio di dettaglio che descrive l'errore verificatosi
     * @post Viene creata una nuova istanza di DatabaseException con messaggio pari a msg.
     */
    public DatabaseException(String msg) {
        super(msg);
    }
}