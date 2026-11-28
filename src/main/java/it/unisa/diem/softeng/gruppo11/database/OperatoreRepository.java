/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;

/**
 *
 * @author sebastiano
 */
public class OperatoreRepository implements Repository<Operatore>{
    private Database database;
    
    /**
     * 
     * @return una lista di oggetti Aula
     * @brief Recupera tutti gli operatori salvati nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public List<Operatore> scaricaTutti() throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief salva un operatore all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void salva(Operatore elemento) throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    
    /**
     * 
     * @param elemento 
     * @brief elimina un operatore dal database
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
    @Override
    public List<Operatore> scaricaConFiltro(String filtro )throws DatabaseException{
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
}
