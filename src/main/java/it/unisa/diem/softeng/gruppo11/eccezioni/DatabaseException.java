/**
 * @file DatabaseException.java
 * @brief Definisce un'eccezione specifica per la gestione degli errori del database.
 *
 * Questo file contiene la definizione dell'eccezione DatabaseException,
 * utilizzata per segnalare eventuali errori o anomalie durante
 * le operazioni di comunicazione e interazione con il database.
 *
 * @author sebastianoCentore e Francesco Bonito
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.eccezioni;

/**
 * @brief Rappresenta un'eccezione relativa alle operazioni sul database.
 *
 * La classe estende RuntimeException e consente di gestire
 * errori specifici legati all'accesso e alla comunicazione
 * con il database, permettendo di associare un messaggio
 * descrittivo all'errore verificatosi.
 *
 * Fornisce due costruttori: uno senza parametri e uno che
 * consente di specificare un messaggio di dettaglio.
 *
 * @see RuntimeException
 */
public class DatabaseException extends RuntimeException{

    /**
     * Creates a new instance of <code>DatabaseException</code> without detail
     * message.
     */
    public DatabaseException() {
    }

    /**
     * Constructs an instance of <code>DatabaseException</code> with the
     * specified detail message.
     *
     * @param msg the detail message.
     */
    public DatabaseException(String msg) {
        super(msg);
    }
}
