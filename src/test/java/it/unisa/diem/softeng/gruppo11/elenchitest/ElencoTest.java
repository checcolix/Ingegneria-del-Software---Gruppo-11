/**
 * @file ElencoTest.java
 * @brief Definisce la suite di test di unità per la classe astratta Elenco.
 *
 * Questo file contiene l'implementazione della classe di test ElencoTest,
 * responsabile della verifica del contratto di base definito dalla classe
 * generica Elenco mediante una sottoclasse concreta di supporto in memoria.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.Elenco;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la verifica delle operazioni fondamentali di Elenco.
 *
 * La classe ElencoTest utilizza la sottoclasse concreta interna ElencoImpl
 * per istanziare e verificare il comportamento dei metodi di inserimento,
 * recupero ed eliminazione previsti dall'astrazione Elenco.
 *
 * @see Elenco
 * @see DatabaseException
 */
public class ElencoTest {

    private ElencoImpl<String> elenco;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo oggetto ElencoImpl<String> vuoto per garantire
     * l'isolamento tra i singoli metodi di test.
     *
     * @post elenco è inizializzato e non contiene alcun elemento.
     */
    @BeforeEach
    public void setUp() {
        elenco = new ElencoImpl<>();
    }

    /**
     * @brief Verifica l'inserimento di un elemento e il successivo recupero tramite getElementi().
     *
     * Aggiunge una stringa all'elenco e controlla che la lista restituita da
     * getElementi() non sia null, abbia dimensione 1 e contenga l'elemento inserito.
     *
     * @pre  elenco è vuoto.
     * @post getElementi() restituisce una lista di dimensione 1 contenente "Elemento1".
     * @throws DatabaseException se si verifica un errore durante l'operazione sull'elenco
     */
    @Test
    public void testAggiungiEGetElementi() throws DatabaseException {
        elenco.aggiungi("Elemento1");
        List<String> elementi = elenco.getElementi();

        assertNotNull(elementi);
        assertEquals(1, elementi.size());
        assertTrue(elementi.contains("Elemento1"));
    }

    /**
     * @brief Verifica la rimozione di un elemento precedentemente inserito nell'elenco.
     *
     * Inserisce una stringa nell'elenco, ne richiede l'eliminazione tramite
     * elimina() e verifica che la collezione risulti vuota.
     *
     * @pre  elenco è inizializzato.
     * @post elenco risulta vuoto dopo la rimozione di "Elemento1".
     * @throws DatabaseException se si verifica un errore durante l'operazione sull'elenco
     */
    @Test
    public void testEliminaElemento() throws DatabaseException {
        elenco.aggiungi("Elemento1");
        elenco.elimina("Elemento1");

        assertTrue(elenco.getElementi().isEmpty());
    }

    /**
     * @brief Implementazione concreta minimale di Elenco<T> basata su ArrayList in memoria.
     *
     * Fornisce un'implementazione di supporto per testare l'astrazione Elenco<T>
     * senza dipendere da un repository persistente.
     *
     * @see Elenco
     */
    public static class ElencoImpl<T> extends Elenco<T> {
        private final List<T> archivio = new ArrayList<>();

        /**
         * @brief Costruisce una nuova istanza vuota di ElencoImpl.
         *
         * Invoca il costruttore della superclasse Elenco passando null come
         * repository e inizializza l'archivio interno in memoria.
         *
         * @post L'archivio interno è inizializzato come lista vuota.
         */
        public ElencoImpl() {
            super(null); // adatta solo se il costruttore di Elenco richiede un argomento non nullo
        }

        /**
         * @brief Aggiunge un elemento all'archivio in memoria.
         *
         * @param[in] elemento l'elemento da inserire nella collezione
         * @post elemento viene aggiunto in coda ad archivio.
         * @throws DatabaseException mai sollevata nell'implementazione in memoria
         */
        @Override
        public void aggiungi(T elemento) throws DatabaseException {
            archivio.add(elemento);
        }

        /**
         * @brief Rimuove la prima occorrenza dell'elemento specificato dall'archivio in memoria.
         *
         * @param[in] elemento l'elemento da rimuovere dalla collezione
         * @post Se elemento era presente in archivio, viene rimosso; altrimenti archivio resta invariato.
         * @throws DatabaseException mai sollevata nell'implementazione in memoria
         */
        @Override
        public void elimina(T elemento) throws DatabaseException {
            archivio.remove(elemento);
        }

        /**
         * @brief Restituisce una copia della lista degli elementi presenti nell'archivio in memoria.
         *
         * @post Lo stato dell'archivio interno non viene modificato.
         * @return una nuova List<T> contenente tutti gli elementi memorizzati
         * @throws DatabaseException mai sollevata nell'implementazione in memoria
         */
        @Override
        public List<T> getElementi() throws DatabaseException {
            return new ArrayList<>(archivio);
        }
    }
}