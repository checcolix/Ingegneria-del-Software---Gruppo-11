/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;
/**
 *
 * @author sebastiano
 * @brief specializzazione della classe elenco, modella una collezione di aule che interagisce con la repository mediante il reference alla medesima interfaccia
 */
public class ElencoOperatore extends Elenco<Operatore> {

    public ElencoOperatore(Repository<Operatore> repository){
        super(repository);
    }

    public List<Aula> cercaPerCapienza(int capienzaMinima){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    /**
     * 
     * @param elemento 
     * @brief aggiunge l'operatore all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'operatore viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Operatore elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina l'operatore dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'operatore viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Operatore elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief popola la lista con gli operatori ottenuti mediante l'interfaccia repository
     * @return la lista popolata con gli operatori ottenuti dall'interfaccia repository
     *
     */
    @Override
    public List<Operatore> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    
}

    
    
    
    
    
