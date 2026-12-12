/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author sebastiano
 * @brief Interfaccia per le ricerche di aule che incrociano più entità del dominio (aule e prenotazioni).
 *
 * Il Repository recupera i dati filtrando solo sui campi del singolo oggetto.
 * Le ricerche combinate, come quella delle aule libere in una fascia oraria, sono
 * invece delegate alle classi che implementano questa interfaccia, così che
 * Repository resti semplice.
 */
public interface AuleDisponibiliSearcher {
    /**
     * @brief Restituisce tutte le aule disponibili per la prenotazione indicata.
     *
     * Ricava l'intervallo temporale [dataOraInizio, dataOraFine) dall'oggetto
     * Prenotazione passato e seleziona tutte le aule che non hanno alcuna
     * prenotazione sovrapposta in quella fascia oraria (escludendo eventualmente
     * la prenotazione stessa in caso di modifica).
     *
     * @pre  elemento non è null, e elemento.getDataOraInizio() ed elemento.getDataOraFine() non sono null.
     * @pre  elemento.getDataOraInizio() è precedente a elemento.getDataOraFine().
     * @param[in] elemento l'oggetto Prenotazione da cui ricavare la fascia oraria da verificare
     * @return la lista delle aule libere nell'intervallo richiesto (lista vuota se nessuna è libera)
     * @throws DatabaseException se l'accesso al database fallisce
     */
    List<Aula> trovaAuleDisponibili(List<LocalDateTime[]> occorrenze) throws DatabaseException;
    
}
