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
     * @brief la funzione preleva dalla memoria una lista di elementi di tipo T che rispettano una proprietà espressa mediante il parametro di input
     * @return una lista contenente gli elementi filtrati
     * @param[in] filtro , stringa opportunamente costruita, il cui formato è definito nelle classi che lo implementano che serve a dare in input alla funzione un criterio di selezione
     */
    List<T> scaricaConFiltro(String filtro);
    
    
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
