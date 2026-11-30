/**
 * @file ElencoOperatore.java
 * @brief Gestisce una collezione di operatori sincronizzata con il meccanismo di persistenza.
 *
 * Questo file contiene la definizione di una classe specializzata
 * per la gestione degli oggetti Operatore, che consente di organizzare
 * gli operatori localmente e di interagire con il database.
 *
 * @author sebastiano
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;

/**
 * @brief Modella una collezione di operatori gestita attraverso un repository.
 *
 * La classe ElencoOperatore specializza la classe astratta Elenco<Operatore>,
 * definendo una struttura dedicata alla gestione degli oggetti Operatore.
 *
 * Consente di aggiungere ed eliminare operatori dalla collezione
 * e di recuperare gli elementi presenti.
 *
 * Utilizza l'interfaccia Repository<Operatore> per interagire con
 * il meccanismo di persistenza, mantenendo la gestione delle
 * operazioni di memorizzazione separata dalla logica applicativa.
 *
 * @see Elenco
 * @see Operatore
 * @see Repository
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

    
    
    
    
    
