/**
 * @file AuleDisponibiliSearcher.java
 * @brief Definisce l'interfaccia per la ricerca delle aule disponibili su più intervalli temporali.
 *
 * Questo file contiene la dichiarazione dell'interfaccia AuleDisponibiliSearcher,
 * responsabile di disaccoppiare le ricerche combinate tra aule e prenotazioni
 * dalle operazioni di filtraggio su singola entità gestite da Repository.
 *
 * @author Sebastiano Centore
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @brief Interfaccia per le ricerche di aule che incrociano più entità del dominio (aule e prenotazioni).
 *
 * Il Repository recupera i dati filtrando solo sui campi del singolo oggetto.
 * Le ricerche combinate, come quella delle aule libere in una o più fasce orarie,
 * sono invece delegate alle classi che implementano questa interfaccia, così che
 * Repository resti semplice.
 *
 * @see Aula
 * @see Prenotazione
 * @see DatabaseException
 */
public interface AuleDisponibiliSearcher {

    /**
     * @brief Restituisce tutte le aule disponibili per gli intervalli temporali indicati.
     *
     * Analizza ciascun intervallo temporale [inizio, fine) contenuto nella lista
     * passata come parametro e seleziona tutte le aule disponibili che non
     * presentano alcuna prenotazione sovrapposta nelle fasce orarie richieste.
     *
     * @pre  occorrenze non è null e contiene coppie valide [inizio, fine] con inizio precedente a fine.
     * @post Lo stato delle aule e delle prenotazioni persistite non viene modificato.
     * @param[in] occorrenze lista di intervalli temporali [inizio, fine] da verificare
     * @return la lista delle aule libere in tutti gli intervalli richiesti (lista vuota se nessuna è libera)
     * @throws DatabaseException se l'accesso al database fallisce
     */
    List<Aula> trovaAuleDisponibili(List<LocalDateTime[]> occorrenze) throws DatabaseException;

}