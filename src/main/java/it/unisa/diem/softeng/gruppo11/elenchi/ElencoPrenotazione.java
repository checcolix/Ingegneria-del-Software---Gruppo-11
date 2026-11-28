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
 * @brief specializzazione della classe elenco, modella una collection di prenotazioni che interagisce con la repository mediante il reference alla medesima interfaccia
 */
public class ElencoPrenotazione extends Elenco<Prenotazione> {

    public ElencoPrenotazione(Repository<Prenotazione> repository){
        super(repository);
    }

    public List<Prenotazione> cercaPerDocente(Docente docente){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public List<Prenotazione> cercaPerAula(Aula aula){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge la prenotazione all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post la prenotazione viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina la prenotazione dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post la prenotazione viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief popola la lista con le prenotazioni ottenute mediante l'interfaccia repository
     * @return la lista popolata con le prenotazioni ottenute dall'interfaccia repository
     *
     */
    @Override
    public List<Prenotazione> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}
