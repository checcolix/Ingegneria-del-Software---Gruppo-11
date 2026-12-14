/**
 * @file Model.java
 * @brief Definisce la classe base astratta per i modelli dati del pattern MVC.
 *
 * Questo file contiene l'implementazione della classe generica Model<T, E>,
 * che funge da livello intermedio tra le collezioni del dominio (Elenco) e
 * i componenti dell'interfaccia grafica JavaFX, mantenendo sincronizzata una
 * ObservableList con lo stato dell'elenco sottostante.
 *
 * @author Sebastiano Centore
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import javafx.collections.*;

/**
 * @brief Generalizzazione di un Model che gestisce gli elementi del dominio secondo il pattern MVC.
 *
 * La classe astratta Model interagisce con il livello di dominio attraverso un
 * riferimento ad Elenco<T> e mantiene una ObservableList<T> collegabile ai controlli
 * della View. Incapsula le operazioni di aggiunta e rimozione per garantire che la
 * lista osservabile e l'elenco del dominio restino sempre allineati.
 *
 * @tparam T tipo degli elementi del dominio gestiti dal Model
 * @tparam E tipo dell'Elenco specializzato che contiene gli elementi di tipo T
 *
 * @invariant La lista osservabile lista e l'elenco del dominio elenco contengono
 *            gli stessi elementi dopo ogni operazione di aggiunta o rimozione.
 *
 * @see Elenco
 * @see ObservableList
 */
public abstract class Model<T, E extends Elenco<T>> {
    /** Lista osservabile degli elementi, collegabile ai componenti della View. */
    private ObservableList<T> lista;
    /** Elenco del dominio attraverso cui il Model accede agli elementi e alla persistenza. */
    private E elenco;

    /**
     * @brief Costruisce un nuovo Model associandolo all'elenco del dominio specificato.
     *
     * Memorizza il riferimento all'elenco passato come parametro e inizializza la
     * lista osservabile popolandola con gli elementi eventualmente già presenti
     * nell'elenco al momento della creazione.
     *
     * @pre  elenco non è null.
     * @param[in] elenco elenco del dominio da associare al Model, già collegato al proprio repository
     * @post Il Model è associato ad elenco e la lista osservabile è inizializzata con gli elementi di elenco.
     * @throws DatabaseException se si verifica un errore di accesso al database durante l'inizializzazione
     */
    public Model(E elenco) throws DatabaseException {
        this.elenco = elenco;
        this.lista = FXCollections.observableArrayList(elenco.getElementi());
    }

    /**
     * @brief Restituisce la lista osservabile degli elementi gestiti dal Model.
     *
     * Consente ai controller e ai componenti dell'interfaccia grafica (come TableView
     * e ComboBox) di osservare e visualizzare dinamicamente le variazioni della collezione.
     *
     * @post Lo stato interno del Model non viene modificato.
     * @return la ObservableList degli elementi di tipo T
     */
    public ObservableList<T> getLista() {
        return lista;
    }

    /**
     * @brief Restituisce l'elenco del dominio associato al Model.
     *
     * Fornisce l'accesso diretto all'istanza specializzata di Elenco per eseguire
     * ricerche filtrate o operazioni specifiche del sottotipo.
     *
     * @post Lo stato interno del Model non viene modificato.
     * @return l'Elenco specializzato di tipo E
     */
    public E getElenco() {
        return elenco;
    }

    /**
     * @brief Aggiunge un elemento all'elenco del dominio e alla lista osservabile, se non già presente.
     *
     * Verifica preliminarmente se l'elemento appartiene già all'elenco; in caso negativo
     * ne richiede l'inserimento nell'elenco del dominio (e nella relativa persistenza)
     * e lo aggiunge alla lista osservabile per aggiornare la vista.
     *
     * @pre  elemento non è null.
     * @param[in] elemento elemento di tipo T da aggiungere
     * @post Se l'elemento non era già presente, risulta inserito sia nell'elenco sia nella lista osservabile;
     *       altrimenti elenco e lista restano invariati.
     * @return true se l'elemento è stato aggiunto, false se era già presente
     * @throws DatabaseException se il salvataggio nella persistenza fallisce
     */
    public boolean aggiungi(T elemento) throws DatabaseException {
        if (elenco.getElementi().contains(elemento)) {
            return false;
        }
        elenco.aggiungi(elemento);
        lista.add(elemento);
        return true;
    }

    /**
     * @brief Rimuove un elemento dall'elenco del dominio e dalla lista osservabile.
     *
     * Delega all'elenco del dominio l'eliminazione dell'elemento (inclusa la sincronizzazione
     * con la persistenza) e lo rimuove contestualmente dalla lista osservabile della vista.
     *
     * @pre  elemento non è null.
     * @param[in] elemento elemento di tipo T da rimuovere
     * @post L'elemento risulta rimosso sia dall'elenco del dominio sia dalla lista osservabile.
     * @throws DatabaseException se l'eliminazione nella persistenza fallisce
     */
    public void rimuovi(T elemento) throws DatabaseException {
        elenco.elimina(elemento);
        lista.remove(elemento);
    }
}