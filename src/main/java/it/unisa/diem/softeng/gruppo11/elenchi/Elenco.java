/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import java.util.*;
import it.unisa.diem.softeng.gruppo11.database.*;
/**
 *
 * 
 * @author sebastiano
 */

/**
 * 
 * @author sebastiano
 * @brief Classe astratta che modella un generico elenco che può scambiare elementi della classe T mediante 
 * l'interfaccia repository, modella quindi una collection di T collegata ad un meccanismo di persistenza (database, file, altro)
 * @invariant l'elenco al runtime, in questo caso una mappa e l'elenco "remoto" di interazione mediante repository,
 * vengono mantenuti coerenti in ogni operazione di aggiunta e rimozione
 * @param <T> 
 */
public abstract class Elenco<T> {
    /**
     * @brief interfaccia repository per interazione con meccanismo di persistenza
     */
    protected final Repository<T> repository;
    
    /**
     * @brief tipo Mappa modella l'elenco in locale, la chiave è una stringa, il valore è il tipo T
     */
    protected Map<String,T> elementi;
    
    public Elenco(Repository<T> repository){
        this.repository=repository;
        this.elementi = new HashMap<>();
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge l'elemento all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'elemento viene aggiunto all'elenco esterno e all'elenco interno
     */
    public abstract void aggiungi(T elemento);
    
    /**
     * 
     * @param elemento 
     * @brief elimina l'elemento dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'elemento viene eliminato dall'elenco esterno e dall'elenco interno
     */
    public abstract void elimina(T elemento);
    
    
    /**
     * @brief popola la lista con gli elementi ottenuti mediante l'interfaccia repository
     * @return la lista popolata con gli elementi ottenuti dall'interfaccia repository
     *
     */
    public abstract List<T> getElementi(); //shallow copy
    
    
}
