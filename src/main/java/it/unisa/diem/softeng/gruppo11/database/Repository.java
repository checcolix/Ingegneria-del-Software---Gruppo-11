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

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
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
     * @brief Scarica tutti gli elementi presenti nel database.
     *
     * @return una lista contenente gli elementi per tutti i record presenti
     * @throws DatabaseException se si verifica un errore durante l'accesso al database
     */
    List<T> scaricaTutti() throws DatabaseException;
    
    
    /**
     * @brief Scarica gli elementi che soddisfano tutti i criteri di filtro indicati (ricerca per prefisso).
     *
     * I criteri sono espressi da due array allineati per posizione: il criterio
     * i-esimo è la coppia (campi[i], valori[i]). Gli elementi restituiti
     * soddisfano tutte le coppie contemporaneamente. La ricerca non richiede una
     * corrispondenza esatta: il valore del campo deve iniziare con il prefisso
     * indicato (senza distinzione tra maiuscole e minuscole).
     *
     * @pre  campi e valori non sono null e hanno la stessa lunghezza.
     * @pre  Ogni elemento di campi è il nome di un campo di dominio valido.
     * @param[in] campi nomi dei campi su cui filtrare
     * @param[in] valori prefissi da cercare, nella stessa posizione del campo corrispondente in campi
     * @return gli elementi i cui campi iniziano con i valori indicati per tutti i criteri, lista vuota se nessuno corrisponde
     * @throws DatabaseException se si verifica un errore durante la ricerca nel database
     */
    List<T> scaricaConFiltro(String[] campi, String[] valori) throws DatabaseException;
    
    
    /**
     * @brief Memorizza un nuovo elemento all'interno del database.
     *
     * Inserisce un nuovo record contenente tutti gli attributi dell'elemento
     * passato nel corrispondente meccanismo di persistenza.
     *
     * @pre  elemento non è null e la sua chiave primaria non è già presente nel database.
     * @pre  I valori dell'elemento rispettano tutti i vincoli di integrità (NOT NULL, UNIQUE, CHECK, FOREIGN KEY) della tabella.
     * @param[in] elemento l'oggetto di dominio da memorizzare
     * @throws DatabaseException se si verifica un errore durante il salvataggio o la violazione di un vincolo del database
     */
    void salva(T elemento) throws DatabaseException;

    /**
     * @brief Elimina un elemento esistente dal database.
     *
     * Identifica il record corrispondente tramite la chiave primaria
     * dell'elemento passato e lo rimuove definitivamente dal meccanismo di persistenza.
     *
     * @pre  elemento non è null e la sua chiave primaria identifica un record esistente nel database.
     * @pre  Il record non è referenziato da vincoli di chiave esterna (FOREIGN KEY) che ne impediscono la rimozione.
     * @param[in] elemento l'oggetto di dominio contenente l'identificativo del record da eliminare
     * @throws DatabaseException se si verifica un errore durante l'eliminazione o la violazione di un vincolo del database
     */
    void elimina(T elemento) throws DatabaseException;
    
    /**
     * @brief Aggiorna i dati di un elemento esistente all'interno del database.
     *
     * Identifica il record corrispondente tramite la chiave primaria
     * dell'elemento passato e sovrascrive tutti i restanti campi con i nuovi
     * valori contenuti nell'oggetto.
     *
     * @pre  elemento non è null e la sua chiave primaria identifica un record già presente nel database.
     * @pre  I nuovi valori rispettano tutti i vincoli di integrità (NOT NULL, UNIQUE, CHECK, FOREIGN KEY) della tabella.
     * @param[in] elemento l'oggetto contenente l'identificativo del record da modificare e i nuovi dati da salvare
     * @throws DatabaseException se si verifica un errore durante l'aggiornamento o la violazione di un vincolo del database
     */
    void aggiorna(T elemento) throws DatabaseException;
}