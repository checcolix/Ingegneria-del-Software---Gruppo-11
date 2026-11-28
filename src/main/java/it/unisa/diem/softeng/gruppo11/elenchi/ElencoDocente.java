/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.*;
/**
 *
 * @author sebastiano
 * @brief specializzazione della classe elenco, modella una collezione di docenti che interagisce con la repository mediante il reference alla medesima interfaccia
 */
public class ElencoDocente extends Elenco<Docente>{
    
    public ElencoDocente(Repository<Docente> repository){
        super(repository);
    
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge un docente all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post il docente viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Docente elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina il docente dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post il docente viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Docente elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief popola la lista con i docenti ottenuti mediante l'interfaccia repository
     * @return la lista popolata con i docenti ottenuti dall'interfaccia repository
     *
     */
    @Override
    public List<Docente> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    public List<Docente> cercaPerCognome(String cognome){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    // restituisce null se non esiste un docente con quella email
    public Docente cercaPerEmail(String email){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}