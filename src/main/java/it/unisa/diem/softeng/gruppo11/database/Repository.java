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
 * @author Francesco Bonito, sebastianoCentore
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
    * @brief Scarica gli elementi che soddisfano tutti i criteri di filtro indicati.
    *
    * I criteri sono espressi da due array allineati per posizione: il criterio
    * i-esimo è la coppia (filtro[i], valore[i]). Gli elementi restituiti
    * soddisfano tutte le coppie contemporaneamente.
    *
    * @pre  filtro e valore non sono null e hanno la stessa lunghezza.
    * @pre  Ogni elemento di filtro è il nome di un campo di dominio valido.
    * @param[in] filtro nomi dei campi su cui filtrare
    * @param[in] valore valori da cercare, nella stessa posizione del campo corrispondente in filtro
    * @return gli elementi che corrispondono a tutti i criteri, lista vuota se nessuno corrisponde
    * @throws DatabaseException se l'accesso al database fallisce
    */
    List<T> scaricaConFiltro(String[] campi, String[] valori);
    
    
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
    void elimina(T elemento);
    
    /**
     * 
     * @param elemento 
     */
    public void aggiorna(T elemento);
}
