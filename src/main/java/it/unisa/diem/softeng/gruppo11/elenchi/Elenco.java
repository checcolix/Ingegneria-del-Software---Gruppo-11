/**
 * @file Elenco.java
 * @brief Definisce una struttura generica per la gestione di collezioni di elementi.
 *
 * Questo file contiene la definizione di una classe astratta
 * che modella un elenco di elementi di tipo generico T,
 * consentendo di gestirli sia localmente in memoria sia
 * attraverso un'interfaccia Repository per la persistenza
 * dei dati.
 *
 * @author sebastiano
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import java.util.*;
import it.unisa.diem.softeng.gruppo11.database.*;

/**
 * @brief Modella un elenco generico di elementi sincronizzato con un meccanismo di persistenza.
 *
 * La classe astratta Elenco<T> rappresenta una collezione
 * di elementi di tipo generico T, consentendo di gestirli
 * attraverso una struttura dati locale e un'interfaccia Repository.
 *
 * Definisce le operazioni astratte per aggiungere ed eliminare
 * elementi dall'elenco e per recuperare gli elementi memorizzati,
 * demandando alle classi concrete l'implementazione delle
 * operazioni specifiche.
 *
 * Utilizza una mappa per organizzare gli elementi localmente
 * e un repository per gestire la persistenza dei dati.
 *
 * @invariant L'elenco locale e quello remoto, gestito attraverso
 * il repository, vengono mantenuti coerenti durante le operazioni
 * di aggiunta e rimozione degli elementi.
 *
 * @param <T> tipo degli elementi contenuti nell'elenco.
 *
 * @see Repository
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
    
    /**
     * @brief Verifica se una stringa è null o composta esclusivamente da spazi bianchi.
     *
     * @param[in] s stringa da controllare
     * @return true se la stringa è null o vuota/soli spazi, false altrimenti
     */
    protected boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
    
    
}
