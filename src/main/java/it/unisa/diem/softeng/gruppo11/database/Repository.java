/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;
import java.util.*;
/**
 *
 * @author francescob, sebastianoCentore
 * @param <T>
 * @brief l'interfacccia definisce la firma dei metodi attraverso le quali sarà possibile interagire con un meccanismo di persistenza, che esso sia uno file oppure un database esterno remoto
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
