/**
 * @brief Modella una collezione di aule gestita attraverso un repository.
 *
 * La classe ElencoAula specializza la classe astratta Elenco<Aula>,
 * definendo una struttura dedicata alla gestione degli oggetti Aula.
 *
 * Consente di aggiungere ed eliminare aule dalla collezione,
 * recuperare gli elementi presenti e ricercare le aule in base
 * alla capienza minima richiesta.
 *
 * Utilizza l'interfaccia Repository<Aula> per interagire con
 * il meccanismo di persistenza, mantenendo la gestione delle
 * operazioni di memorizzazione separata dalla logica applicativa.
 *
 * @see Elenco
 * @see Aula
 * @see Repository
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
public class ElencoAula extends Elenco<Aula> {
    
    public ElencoAula(Repository<Aula> repository){
        super(repository);
    }

    
    
    public List<Aula> cercaPerCapienza(int capienzaMinima){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge un'aula all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'aula viene aggiunta all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Aula elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    /**
     * 
     * @param elemento 
     * @brief elimina l'aula dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'aula viene eliminato dall'elenco esterno e dall'elenco interno
     */
    
    @Override
    public void elimina(Aula elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     * @brief popola la lista con le aule ottenute mediante l'interfaccia repository
     * @return la lista popolata con le aule ottenuti dall'interfaccia repository
     *
     */    @Override
    public List<Aula> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    
}
