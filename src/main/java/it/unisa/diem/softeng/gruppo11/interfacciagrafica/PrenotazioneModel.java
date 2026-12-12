/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.database.Database;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliSearcher;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.scene.control.Alert;

/**
 *
 * @author sebastiano
 */
public class PrenotazioneModel extends Model<Prenotazione, ElencoPrenotazione> {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    
    private AuleDisponibiliSearcher auleDisponibiliSearcher;
    
    public PrenotazioneModel(ElencoPrenotazione elenco, AuleDisponibiliSearcher auleDisponibiliSearcher ) throws DatabaseException {
        super(elenco);
        this.auleDisponibiliSearcher=auleDisponibiliSearcher;
    }
    
        public List<Aula> getAuleLibere(List<LocalDateTime[]> occorrenze) throws DatabaseException {
            return auleDisponibiliSearcher.trovaAuleDisponibili(occorrenze);
    }
    
        
    /**
    * @brief Verifica che il docente non abbia altre prenotazioni sovrapposte alle fasce orarie indicate.
    *
    * Controlla ciascuna fascia oraria richiesta (singola o ricorrente) confrontandola con le
    * prenotazioni presenti nell'elenco: c'è conflitto se il docente è già assegnato a una
    * prenotazione la cui fascia oraria si sovrappone. Due fasce adiacenti (la fine di una
    * coincide con l'inizio dell'altra) non sono considerate sovrapposte.
    * Il controllo si ferma al primo conflitto trovato.
    *
    * @pre  docente e intervalli non sono null; ogni elemento di intervalli è una coppia
    *       {dataOraInizio, dataOraFine} con dataOraInizio precedente a dataOraFine.
    * @post L'elenco e la lista osservabile non vengono modificati.
    *
    * @param[in] docente    docente di cui verificare la disponibilità
    * @param[in] intervalli fasce orarie richieste, ciascuna come coppia {dataOraInizio, dataOraFine}
    *
    * @return null se il docente è libero in tutte le fasce orarie; altrimenti il messaggio
    *         che descrive il primo conflitto trovato (docente, aula e fascia oraria)
    */    
    public String verificaDisponibilitaDocente(Docente docente,List<LocalDateTime[]> intervalli){
        // 1. Calcola tutti gli intervalli (singolo o ricorrenti) e verifica se il docente è già impegnato
            for (LocalDateTime[] slot : intervalli) {
                for (Prenotazione esistente : getElenco().getElementi()) {
                    if (esistente.getDocente().equals(docente)
                            && slot[0].isBefore(esistente.getDataOraFine())
                            && slot[1].isAfter(esistente.getDataOraInizio())) {
                        return "Il docente " + docente + " sta già tenendo un'altra lezione in aula: '"+esistente.getAula()+"',in questa fascia oraria ("
                                        + slot[0].format(FORMATO) + " - " + slot[1].toLocalTime() + ")."; // Il docente non è libero
                    }
                }
            }
            return null;
    }
    
    public void eliminaPrenotazioneRicorrente(Prenotazione p, LocalDate dpInizio,LocalDate dpFine) throws DatabaseException{
        // Copia la lista per evitare ConcurrentModificationException durante model.rimuovi(x)
        for (Prenotazione x : new ArrayList<>(getElenco().getElementi())) {
            LocalDate data = x.getDataOraInizio().toLocalDate();
            boolean inIntervallo = (dpInizio == null || !data.isBefore(dpInizio))
                                && (dpFine == null || !data.isAfter(dpFine));

            if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza()) && inIntervallo) {
                rimuovi(x);
            }
        }
    }
    
}   
    

