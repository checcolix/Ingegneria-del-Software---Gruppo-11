/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.util.List;

/**
 *
 * @author sebastiano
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
