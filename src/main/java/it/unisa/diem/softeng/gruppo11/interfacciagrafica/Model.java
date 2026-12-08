/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import javafx.collections.*;

/**
 *
 * @author sebastiano
 * @brief Generalizzazione di un Model che gestisce gli elementi del dominio (Pattern MVC)
 *
 * Interagisce con il dominio attraverso un tipo Elenco, mantiene un riferimento
 * ad una ObservableList per agevolare il compito del controller
 * Ri-incapsula i metodi di aggiunta e modifica per garantire coerenza tra lista osservabile ed elenc
 *
 * @tparam T Tipo degli elementi del dominio gestiti dal Model
 * @tparam E Tipo dell'Elenco specializzato che contiene gli elementi di tipo T
 */
public abstract class Model<T, E extends Elenco<T>> {
    /// Lista osservabile degli elementi, collegabile ai componenti della View
    private ObservableList<T> lista;
    /// Elenco del dominio attraverso cui il Model accede agli elementi
    private E elenco;

    /**
     * @brief Costruttore del Model
     *
     * Associa al Model l'elenco del dominio e inizializza la lista osservabile vuota.
     *
     * @param[in] elenco Elenco del dominio da associare al Model, è già associato al proprio repository
     *
     * @pre elenco != null
     * @post La lista osservabile è inizializzata e vuota
     */
    public Model(E elenco) throws DatabaseException {
        this.elenco = elenco;
        this.lista = FXCollections.observableArrayList(elenco.getElementi());
    }

    /**
     * @brief Restituisce la lista osservabile degli elementi
     *
     * @return La ObservableList degli elementi di tipo T
     */
    public ObservableList<T> getLista() {
        return lista;
    }

    /**
     * @brief Restituisce l'elenco del dominio associato al Model
     *
     * @return L'Elenco specializzato di tipo E
     */
    public E getElenco() {
        return elenco;
    }
    
    /**
    * @brief Aggiunge un elemento all'elenco del dominio, se non è già presente
    * @pre  elemento != null
    * @post se l'elemento non era presente, è aggiunto sia nell'elenco sia nella lista osservabile;
    *       altrimenti elenco e lista restano invariati
    * @param[in] elemento elemento da aggiungere
    * @return true se l'elemento è stato aggiunto, false se era già presente
    */
   public boolean aggiungi(T elemento) throws DatabaseException{
       if (elenco.getElementi().contains(elemento)) {
           return false;
       }
       elenco.aggiungi(elemento);
       lista.add(elemento);
       return true;
   }
    /**
     * @brief Rimuove un elemento all'elenco del dominio associato al Model
     * @post l'elemento è rimosso sia nell'elenco sia nella lista osservabile
     */
    public void rimuovi(T elemento) throws DatabaseException {
    elenco.elimina(elemento);
    lista.remove(elemento);
    }
}