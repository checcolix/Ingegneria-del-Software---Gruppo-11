/**
 * @file PersonaTest.java
 * @brief Definisce la suite di test di unità per la classe astratta Persona.
 *
 * Questo file contiene l'implementazione della classe di test PersonaTest,
 * responsabile della verifica funzionale del costruttore, dei metodi getter e
 * setter, nonché del contratto dei metodi equals() e hashCode() della classe
 * base Persona mediante sottoclassi concrete di supporto.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.personetest;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi e del contratto di Persona.
 *
 * La classe PersonaTest utilizza due sottoclassi concrete interne di supporto
 * (PersonaStub e AltraPersonaStub) per istanziare la classe astratta Persona
 * e verificare sia la gestione dei dati anagrafici sia il confronto di
 * uguaglianza e coerenza dell'hash code basato su classe concreta ed email.
 *
 * @see Persona
 */
public class PersonaTest {

    private Persona persona;

    /**
     * @brief Sottoclasse concreta minimale di Persona utilizzata per i test di unità.
     *
     * Consente di istanziare la classe astratta Persona inoltrando i parametri
     * anagrafici al costruttore della superclasse.
     *
     * @see Persona
     */
    // Sottoclasse concreta minima per testare la classe astratta Persona
    private static class PersonaStub extends Persona {

        /**
         * @brief Costruisce una nuova istanza di PersonaStub con i dati anagrafici specificati.
         *
         * @param[in] nome    nome della persona
         * @param[in] cognome cognome della persona
         * @param[in] email   indirizzo email della persona
         * @post L'istanza è inizializzata con i dati anagrafici forniti.
         */
        public PersonaStub(String nome, String cognome, String email) {
            super(nome, cognome, email);
        }
    }

    /**
     * @brief Seconda sottoclasse concreta di Persona per verificare il controllo del tipo concreto in equals().
     *
     * Permette di testare che due istanze appartenenti a sottoclassi diverse
     * di Persona non risultino uguali anche in presenza della medesima email.
     *
     * @see Persona
     */
    // Seconda sottoclasse per verificare che getClass() != o.getClass() in equals()
    private static class AltraPersonaStub extends Persona {

        /**
         * @brief Costruisce una nuova istanza di AltraPersonaStub con i dati anagrafici specificati.
         *
         * @param[in] nome    nome della persona
         * @param[in] cognome cognome della persona
         * @param[in] email   indirizzo email della persona
         * @post L'istanza è inizializzata con i dati anagrafici forniti.
         */
        public AltraPersonaStub(String nome, String cognome, String email) {
            super(nome, cognome, email);
        }
    }

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo oggetto PersonaStub con nome "Mario", cognome "Rossi"
     * ed email "m.rossi@unisa.it".
     *
     * @post persona è inizializzata e pronta per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        persona = new PersonaStub("Mario", "Rossi", "m.rossi@unisa.it");
    }

    /**
     * @brief Verifica la corretta inizializzazione degli attributi tramite il costruttore e i metodi getter.
     *
     * @pre  persona è inizializzata con i valori predefiniti in setUp().
     * @post getNome(), getCognome() e getEmail() restituiscono esattamente i valori impostati.
     */
    @Test
    public void testCostruttoreEGetter() {
        assertEquals("Mario", persona.getNome());
        assertEquals("Rossi", persona.getCognome());
        assertEquals("m.rossi@unisa.it", persona.getEmail());
    }

    /**
     * @brief Verifica l'aggiornamento del nome tramite setNome().
     *
     * @pre  persona è inizializzata.
     * @post persona.getNome() restituisce "Luigi".
     */
    @Test
    public void testSetNome() {
        persona.setNome("Luigi");
        assertEquals("Luigi", persona.getNome());
    }

    /**
     * @brief Verifica l'aggiornamento del cognome tramite setCognome().
     *
     * @pre  persona è inizializzata.
     * @post persona.getCognome() restituisce "Verdi".
     */
    @Test
    public void testSetCognome() {
        persona.setCognome("Verdi");
        assertEquals("Verdi", persona.getCognome());
    }

    /**
     * @brief Verifica l'aggiornamento dell'indirizzo email tramite setEmail().
     *
     * @pre  persona è inizializzata.
     * @post persona.getEmail() restituisce "l.verdi@unisa.it".
     */
    @Test
    public void testSetEmail() {
        persona.setEmail("l.verdi@unisa.it");
        assertEquals("l.verdi@unisa.it", persona.getEmail());
    }

    /**
     * @brief Verifica la proprietà riflessiva di equals() confrontando una persona con se stessa.
     *
     * @pre  persona non è null.
     * @post persona.equals(persona) restituisce true.
     */
    @Test
    public void testEqualsStessoOggetto() {
        assertTrue(persona.equals(persona));
    }

    /**
     * @brief Verifica che equals() restituisca false nel confronto con null.
     *
     * @pre  persona non è null.
     * @post persona.equals(null) restituisce false.
     */
    @Test
    public void testEqualsNull() {
        assertFalse(persona.equals(null));
    }

    /**
     * @brief Verifica che due istanze della stessa sottoclasse con la stessa email risultino uguali e abbiano lo stesso hashCode().
     *
     * Istanzia un secondo oggetto PersonaStub con nome e cognome differenti ma
     * con la medesima email di persona, accertando sia l'uguaglianza tramite
     * equals() sia l'identità dei valori restituiti da hashCode().
     *
     * @pre  persona e altra sono istanze di PersonaStub con email "m.rossi@unisa.it".
     * @post persona.equals(altra) restituisce true e persona.hashCode() coincide con altra.hashCode().
     */
    @Test
    public void testEqualsStessaClasseEStessaEmail() {
        Persona altra = new PersonaStub("NomeDiverso", "CognomeDiverso", "m.rossi@unisa.it");
        assertTrue(persona.equals(altra));
        assertEquals(persona.hashCode(), altra.hashCode());
    }

    /**
     * @brief Verifica che equals() restituisca false per due persone della stessa classe con email diverse.
     *
     * @pre  persona ha email "m.rossi@unisa.it" e altra ha email "altro@unisa.it".
     * @post persona.equals(altra) restituisce false.
     */
    @Test
    public void testEqualsEmailDiversa() {
        Persona altra = new PersonaStub("Mario", "Rossi", "altro@unisa.it");
        assertFalse(persona.equals(altra));
    }

    /**
     * @brief Verifica che equals() restituisca false per oggetti di sottoclassi diverse anche a parità di email.
     *
     * Confronta persona (istanza di PersonaStub) con altraClasse (istanza di
     * AltraPersonaStub) aventi la stessa email istituzionale, verificando che
     * il controllo sulla classe concreta impedisca l'uguaglianza.
     *
     * @pre  persona è di tipo PersonaStub e altraClasse è di tipo AltraPersonaStub con la stessa email.
     * @post persona.equals(altraClasse) restituisce false.
     */
    @Test
    public void testEqualsClasseDiversaConStessaEmail() {
        Persona altraClasse = new AltraPersonaStub("Mario", "Rossi", "m.rossi@unisa.it");
        assertFalse(persona.equals(altraClasse));
    }

    /**
     * @brief Verifica il comportamento di equals() e hashCode() quando l'indirizzo email è null.
     *
     * Crea due istanze di PersonaStub entrambe con email null e verifica che
     * risultino uguali secondo equals() e producano lo stesso valore hashCode()
     * senza sollevare NullPointerException.
     *
     * @pre  senzaEmail1 e senzaEmail2 sono istanze di PersonaStub con email null.
     * @post senzaEmail1.equals(senzaEmail2) restituisce true e i rispettivi hashCode() coincidono.
     */
    @Test
    public void testHashCodeConEmailNull() {
        Persona senzaEmail1 = new PersonaStub("Mario", "Rossi", null);
        Persona senzaEmail2 = new PersonaStub("Luigi", "Bianchi", null);
        assertTrue(senzaEmail1.equals(senzaEmail2));
        assertEquals(senzaEmail1.hashCode(), senzaEmail2.hashCode());
    }
}