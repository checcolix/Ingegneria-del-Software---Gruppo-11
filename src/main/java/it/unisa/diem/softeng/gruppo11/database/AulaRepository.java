/**
 * @file AulaRepository.java
 * @brief Gestisce l'accesso ai dati delle aule memorizzate nel database.
 *
 * Questa classe si occupa di recuperare, salvare, eliminare
 * e filtrare gli oggetti Aula presenti nel database,
 * fornendo un livello di astrazione tra la logica applicativa
 * e la gestione della persistenza dei dati.
 *
 * @author sebastianoCentore
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.util.List;

/**
 * @brief Gestisce le operazioni di persistenza degli oggetti Aula.
 *
 * La classe implementa l'interfaccia Repository<Aula>,
 * definendo le operazioni necessarie per interagire con
 * il database relativamente ai dati delle aule.
 *
 * Consente di recuperare tutte le aule, salvarne di nuove,
 * eliminarle e recuperarle attraverso specifici criteri di filtro.
 *
 * @see Repository
 * @see Aula
 * @see Database
 * @see DatabaseException
 */
public class AulaRepository implements Repository<Aula>{
    private Database database;
    
    /**
     * 
     * @return una lista di oggetti Aula
     * @brief Recupera tutte le aule salvate nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database 
     */
    @Override
    public List<Aula> scaricaTutti() throws DatabaseException {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    
    /**
     * 
     * @param elemento 
     * @brief salva un'aula all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database 
     *
     */
    @Override
    public void salva(Aula elemento) throws DatabaseException {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina un'aula dal database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void elimina(Aula elemento) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
    * @brief Scarica gli elementi che soddisfano tutti i criteri di filtro indicati.
    *
    * I criteri sono espressi da due array allineati per posizione: il criterio
    * i-esimo è la coppia (filtro[i], valore[i]). Gli elementi restituiti
    * soddisfano tutte le coppie contemporaneamente.
    *
    * @pre  filtro e valore non sono null e hanno la stessa lunghezza.
    * @pre  Ogni elemento di filtro è il nome di un campo di dominio valido.
    * @param[in] filtro nomi dei campi su cui filtrare
    * @param[in] valore valori da cercare, nella stessa posizione del campo corrispondente in filtro
    * @return gli elementi che corrispondono a tutti i criteri, lista vuota se nessuno corrisponde
    * @throws DatabaseException se l'accesso al database fallisce
    */
   @Override
   public List<Aula> scaricaConFiltro(String[] filtro, String[] valore) throws DatabaseException {
       throw new UnsupportedOperationException("Not supported yet.");
   }
    
}
