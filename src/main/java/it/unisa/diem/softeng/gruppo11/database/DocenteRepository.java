/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;

/**
 *
 * @author sebastiano
 */
public class DocenteRepository implements Repository<Docente>{
    private Database database;
    
    
    /**
     * 
     * @return una lista di oggetti Aula
     * @brief Recupera tutti i docenti salvati nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public List<Docente> scaricaTutti() throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    /**
     * 
     * @param elemento 
     * @brief salva un docente all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void salva(Docente elemento) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina un docente dal database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void elimina(String id) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param filtro , una stringa opportunamente costruita per effettuare una query al database
     * @return una lista di tutti gli elementi prelevati dalla query inviata al database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    /**
    * @param campo nome del campo di dominio su cui filtrare
    * @param valore valore da cercare
    * @return gli elementi che corrispondono al filtro
    */
    @Override
    public List<Docente> scaricaConFiltro(String filtro , String valore) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
