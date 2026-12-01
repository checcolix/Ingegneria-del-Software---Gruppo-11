/**
 * @file Repository.java
 * @brief Definisce l'interfaccia per la gestione della persistenza dei dati.
 *
 * Questo file definisce un'interfaccia generica che stabilisce
 * le operazioni fondamentali per interagire con un meccanismo
 * di persistenza, indipendentemente dal fatto che i dati siano
 * memorizzati su file oppure all'interno di un database esterno
 * o remoto.
 *
 * @author francescob, sebastianoCentore
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.database;
import java.util.*;

/**
 * @brief Definisce le operazioni generiche per la gestione della persistenza dei dati.
 *
 * L'interfaccia Repository<T> stabilisce un contratto comune
 * per le classi che si occupano della memorizzazione e del
 * recupero degli oggetti all'interno di un meccanismo di persistenza.
 *
 * Definisce le operazioni necessarie per recuperare tutti gli
 * elementi, effettuare ricerche tramite filtri, salvare nuovi
 * elementi ed eliminarli attraverso il loro identificativo.
 *
 * Il parametro generico T consente di utilizzare la stessa
 * interfaccia per differenti tipologie di oggetti.
 *
 * @param <T> tipo degli oggetti gestiti dal repository.
 */
public interface Repository<T> {
    
    /**
     * 
     * @return una lista contenente gli elementi per tutti i record presenti
     */
    List<T> scaricaTutti();
    
    
    /**
        * @param campo nome del campo di dominio su cui filtrare (es. "cognome", "email")
        * @param valore valore da cercare
        * @return gli elementi che corrispondono al filtro
    */
    List<T> scaricaConFiltro(String campo, String valore);
    
    
    /**
     * 
     * @param elemento 
     * @brief memorizza l'elemento nel meccanismo di persistenza
     */
    void salva(T elemento);
    
    /**
     * 
     * @param elemento 
     * @brief elimina l'elemento nel meccanismo di persistenza
     */
    void elimina(String id);
    
    
    
}
