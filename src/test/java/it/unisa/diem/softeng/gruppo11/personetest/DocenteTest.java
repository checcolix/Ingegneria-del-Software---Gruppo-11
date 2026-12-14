/**
 * @file DocenteTest.java
 * @brief Definisce la suite di test di unità per la classe Docente.
 *
 * Questo file contiene l'implementazione della classe di test DocenteTest,
 * responsabile della verifica funzionale del costruttore, dei metodi getter e
 * setter, della gestione dell'elenco dei corsi sostenuti e dell'immutabilità
 * dell'indirizzo email istituzionale dell'entità Docente.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.personetest;

import java.util.ArrayList;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi dell'entità Docente.
 *
 * La classe DocenteTest istanzia un oggetto Docente con dati anagrafici e
 * dipartimento predefiniti per accertare la corretta inizializzazione degli
 * attributi, l'aggiunta e la rimozione di corsi senza duplicati e il lancio
 * dell'eccezione prevista in caso di tentativo di modifica dell'email.
 *
 * @see Docente
 * @see ArrayList
 */
public class DocenteTest {

    private Docente docente;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo oggetto Docente con dati anagrafici, email istituzionale,
     * dipartimento "DIEM" e lista dei corsi vuota.
     *
     * @post docente è inizializzato e pronto per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        docente = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
    }

    /**
     * @brief Verifica la corretta inizializzazione degli attributi tramite il costruttore e i relativi metodi getter.
     *
     * Controlla che nome, cognome, email istituzionale, dipartimento e lista dei
     * corsi sostenuti corrispondano ai valori passati in fase di costruzione.
     *
     * @pre  docente è inizializzato con i parametri predefiniti in setUp().
     * @post Tutti i valori restituiti dai getter coincidono con quelli attesi e la lista dei corsi è vuota ma non null.
     */
    @Test
    public void testCostruttoreEGetter() {
        assertEquals("Paolo", docente.getNome());
        assertEquals("Bruno", docente.getCognome());
        assertEquals("p.bruno@unisa.it", docente.getEmail());
        assertEquals("DIEM", docente.getDipartimento());
        assertNotNull(docente.getCorsiSostenuti());
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    /**
     * @brief Verifica l'aggiornamento del dipartimento di appartenenza tramite setDipartimento().
     *
     * @pre  docente è inizializzato con dipartimento "DIEM".
     * @post docente.getDipartimento() restituisce "DIIN".
     */
    @Test
    public void testSetDipartimento() {
        docente.setDipartimento("DIIN");
        assertEquals("DIIN", docente.getDipartimento());
    }

    /**
     * @brief Verifica la sostituzione dell'elenco dei corsi sostenuti tramite setCorsiSostenuti().
     *
     * Crea una nuova ArrayList di corsi, la assegna al docente tramite
     * setCorsiSostenuti() e accerta che dimensione e contenuto della lista
     * restituita corrispondano.
     *
     * @pre  docente è inizializzato con una lista di corsi vuota.
     * @post docente.getCorsiSostenuti() ha dimensione 2 e contiene i corsi assegnati.
     */
    @Test
    public void testSetCorsiSostenuti() {
        ArrayList<String> corsi = new ArrayList<>();
        corsi.add("Ingegneria del Software");
        corsi.add("Basi di Dati");

        docente.setCorsiSostenuti(corsi);
        assertEquals(2, docente.getCorsiSostenuti().size());
        assertTrue(docente.getCorsiSostenuti().contains("Ingegneria del Software"));
    }

    /**
     * @brief Verifica l'aggiunta di un nuovo corso valido all'elenco dei corsi sostenuti.
     *
     * @pre  docente ha una lista di corsi vuota.
     * @post addCorso() restituisce true, la lista dei corsi ha dimensione 1 e contiene "Fondamenti di Programmazione".
     */
    @Test
    public void testAddCorsoValido() {
        assertTrue(docente.addCorso("Fondamenti di Programmazione"));
        assertEquals(1, docente.getCorsiSostenuti().size());
        assertTrue(docente.getCorsiSostenuti().contains("Fondamenti di Programmazione"));
    }

    /**
     * @brief Verifica che addCorso() impedisca l'inserimento di corsi duplicati.
     *
     * Inserisce un corso una prima volta e tenta successivamente di aggiungere
     * la stessa denominazione, verificando che il secondo inserimento venga
     * rifiutato senza alterare la dimensione della lista.
     *
     * @pre  docente è inizializzato.
     * @post La prima chiamata ad addCorso() restituisce true, la seconda restituisce false e la dimensione della lista resta pari a 1.
     */
    @Test
    public void testAddCorsoDuplicato() {
        assertTrue(docente.addCorso("Fondamenti di Programmazione"));
        assertFalse(docente.addCorso("Fondamenti di Programmazione"));
        assertEquals(1, docente.getCorsiSostenuti().size());
    }

    /**
     * @brief Verifica che addCorso() rifiuti l'inserimento di un valore null.
     *
     * @pre  docente ha una lista di corsi vuota.
     * @post addCorso(null) restituisce false e la lista dei corsi rimane vuota.
     */
    @Test
    public void testAddCorsoNull() {
        assertFalse(docente.addCorso(null));
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    /**
     * @brief Verifica la rimozione di un corso presente nell'elenco dei corsi sostenuti.
     *
     * Aggiunge un corso al docente, ne richiede la rimozione tramite
     * removeCorso() e accerta che l'operazione abbia successo svuotando la lista.
     *
     * @pre  docente contiene "Sistemi Operativi" tra i corsi sostenuti.
     * @post removeCorso() restituisce true e la lista dei corsi sostenuti risulta vuota.
     */
    @Test
    public void testRemoveCorsoPresente() {
        docente.addCorso("Sistemi Operativi");
        assertTrue(docente.removeCorso("Sistemi Operativi"));
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    /**
     * @brief Verifica che removeCorso() restituisca false se il corso da rimuovere non è presente.
     *
     * @pre  docente non contiene "Corso Inesistente" tra i corsi sostenuti.
     * @post removeCorso() restituisce false.
     */
    @Test
    public void testRemoveCorsoAssente() {
        assertFalse(docente.removeCorso("Corso Inesistente"));
    }

    /**
     * @brief Verifica che setEmail() sollevi IllegalStateException e mantenga invariata l'email istituzionale.
     *
     * Invoca setEmail() con un nuovo indirizzo email, accertando tramite
     * assertThrows il lancio di IllegalStateException e verificando che
     * l'email originale non venga modificata.
     *
     * @pre  docente è inizializzato con email "p.bruno@unisa.it".
     * @post Viene sollevata IllegalStateException e docente.getEmail() continua a restituire "p.bruno@unisa.it".
     */
    @Test
    public void testSetEmailLanciaEccezione() {
        assertThrows(IllegalStateException.class, () -> {
            docente.setEmail("nuova.email@unisa.it");
        });
        // Verifica che l'email originale non sia stata alterata
        assertEquals("p.bruno@unisa.it", docente.getEmail());
    }
}