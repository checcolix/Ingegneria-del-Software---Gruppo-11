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
    public void elimina(String id) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
    * @param campo nome del campo di dominio su cui filtrare
    * @param valore valore da cercare
    * @return gli elementi che corrispondono al filtro
    */
    @Override
    public List<Aula> scaricaConFiltro(String filtro , String valore) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
