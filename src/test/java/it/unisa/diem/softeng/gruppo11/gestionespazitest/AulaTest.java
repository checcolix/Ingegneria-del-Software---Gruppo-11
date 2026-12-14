/**
 * @file AulaTest.java
 * @brief Definisce la suite di test di unità per la classe Aula.
 *
 * Questo file contiene l'implementazione della classe di test AulaTest,
 * responsabile della verifica funzionale dei costruttori, dei metodi getter e
 * setter, nonché del contratto dei metodi equals() e hashCode() dell'entità
 * di dominio Aula.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.gestionespazitest;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi e del contratto di Aula.
 *
 * La classe AulaTest istanzia oggetti Aula con diverse configurazioni per
 * accertare la corretta inizializzazione degli attributi, l'aggiornamento
 * tramite i metodi mutatori e il rispetto delle proprietà di uguaglianza e
 * coerenza dell'hash code basate sul codice univoco dell'aula.
 *
 * @see Aula
 */
public class AulaTest {
    private Aula aulaNuova;
    private Aula aulaRicostruita;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia due oggetti Aula di prova con lo stesso codice identificativo
     * ("2fe") ma con attributi secondari differenti per testare sia la
     * creazione standard sia la ricostruzione dell'entità.
     *
     * @post aulaNuova e aulaRicostruita sono inizializzati e pronti per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        aulaNuova = new Aula("2fe", "Aula 1", "E2", 1, 150, true, true);
        aulaRicostruita = new Aula("2fe", "Aula 2", "F4", 25, 200, false, true);
    }

    /**
     * @brief Verifica la corretta inizializzazione di tutti gli attributi tramite il costruttore su aulaNuova.
     *
     * Controlla che i metodi getter restituiscano esattamente i valori passati
     * in fase di costruzione per codice, nome, edificio, piano, capienza,
     * elettrificazione e disponibilità.
     *
     * @pre  aulaNuova è istanziata con i parametri predefiniti in setUp().
     * @post Tutti i valori restituiti dai getter coincidono con quelli impostati nel costruttore.
     */
    @Test
    public void testCostruttoreNuovaAula() {
        assertEquals("2fe", aulaNuova.getCodice());
        assertEquals("Aula 1", aulaNuova.getNome());
        assertEquals("E2", aulaNuova.getEdificio());
        assertEquals(1, aulaNuova.getPiano());
        assertEquals(150, aulaNuova.getCapienza());
        assertTrue(aulaNuova.isElettrificata());
        assertTrue(aulaNuova.isDisponibile());
    }

    /**
     * @brief Verifica la corretta inizializzazione degli attributi di aulaRicostruita.
     *
     * Controlla che i metodi getter restituiscano i valori specificati per la
     * seconda istanza di Aula, inclusa la proprietà di elettrificazione impostata a false.
     *
     * @pre  aulaRicostruita è istanziata con i parametri predefiniti in setUp().
     * @post Tutti i valori restituiti dai getter coincidono con quelli impostati nel costruttore.
     */
    @Test
    public void testCostruttoreRicostruzioneAula() {
        assertEquals("2fe", aulaRicostruita.getCodice());
        assertEquals("Aula 2", aulaRicostruita.getNome());
        assertEquals("F4", aulaRicostruita.getEdificio());
        assertEquals(25, aulaRicostruita.getPiano());
        assertEquals(200, aulaRicostruita.getCapienza());
        assertFalse(aulaRicostruita.isElettrificata());
        assertTrue(aulaRicostruita.isDisponibile());
    }

    /**
     * @brief Verifica l'aggiornamento del nome dell'aula tramite setNome().
     *
     * @pre  aulaNuova è inizializzata.
     * @post aulaNuova.getNome() restituisce "Aula 3".
     */
    @Test
    public void testSetNome() {
        aulaNuova.setNome("Aula 3");
        assertEquals("Aula 3", aulaNuova.getNome());
    }

    /**
     * @brief Verifica l'aggiornamento dell'edificio dell'aula tramite setEdificio().
     *
     * @pre  aulaNuova è inizializzata.
     * @post aulaNuova.getEdificio() restituisce "E3".
     */
    @Test
    public void testSetEdificio() {
        aulaNuova.setEdificio("E3");
        assertEquals("E3", aulaNuova.getEdificio());
    }

    /**
     * @brief Verifica l'aggiornamento del piano dell'aula tramite setPiano().
     *
     * @pre  aulaNuova è inizializzata.
     * @post aulaNuova.getPiano() restituisce 2.
     */
    @Test
    public void testSetPiano() {
        aulaNuova.setPiano(2);
        assertEquals(2, aulaNuova.getPiano());
    }

    /**
     * @brief Verifica l'aggiornamento della capienza dell'aula tramite setCapienza().
     *
     * @pre  aulaNuova è inizializzata.
     * @post aulaNuova.getCapienza() restituisce 200.
     */
    @Test
    public void testSetCapienza() {
        aulaNuova.setCapienza(200);
        assertEquals(200, aulaNuova.getCapienza());
    }

    /**
     * @brief Verifica l'aggiornamento dello stato di elettrificazione tramite setElettrificata().
     *
     * @pre  aulaNuova è inizializzata con isElettrificata() pari a true.
     * @post aulaNuova.isElettrificata() restituisce false.
     */
    @Test
    public void testSetElettrificata() {
        aulaNuova.setElettrificata(false);
        assertEquals(false, aulaNuova.isElettrificata());
    }

    /**
     * @brief Verifica l'aggiornamento dello stato di disponibilità tramite setDisponibile().
     *
     * @pre  aulaNuova è inizializzata con isDisponibile() pari a true.
     * @post aulaNuova.isDisponibile() restituisce false.
     */
    @Test
    public void testSetDisponibile() {
        aulaNuova.setDisponibile(false);
        assertEquals(false, aulaNuova.isDisponibile());
    }

    /**
     * @brief Verifica che equals() restituisca false nel confronto con null.
     *
     * @pre  aulaNuova non è null.
     * @post Il confronto di uguaglianza con null ha esito negativo.
     */
    @Test
    public void testEqualsConNull() {
        assertNotEquals(null, aulaNuova);
    }

    /**
     * @brief Verifica la proprietà riflessiva di equals() confrontando un'aula con se stessa.
     *
     * @pre  aulaNuova non è null.
     * @post aulaNuova risulta uguale a se stessa.
     */
    @Test
    public void testEqualsConStessoOggetto() {
        assertEquals(aulaNuova, aulaNuova);
    }

    /**
     * @brief Verifica che equals() restituisca false nel confronto con un oggetto di classe diversa.
     *
     * @pre  aulaNuova è un'istanza di Aula.
     * @post Il confronto di uguaglianza con una String ha esito negativo.
     */
    @Test
    public void testEqualsConOggettoDiverso() {
        assertNotEquals(aulaNuova, "Aula 1");
    }

    /**
     * @brief Verifica che equals() restituisca false per due aule con codice identificativo diverso.
     *
     * @pre  aulaNuova ha codice "2fe" e altraAula ha codice "9zz".
     * @post Le due istanze risultano diverse secondo equals().
     */
    @Test
    public void testEqualsConAuleDiverse() {
        Aula altraAula = new Aula("9zz", "Aula 2", "F4", 25, 200, false, true);
        assertNotEquals(aulaNuova, altraAula);
    }

    /**
     * @brief Verifica la proprietà simmetrica di equals() per due istanze distinte aventi lo stesso codice.
     *
     * Crea una seconda istanza Aula con lo stesso codice "2fe" ma con nome,
     * edificio, piano, capienza e flag diversi, accertando che equals()
     * restituisca true in entrambe le direzioni.
     *
     * @pre  aulaNuova e aulaCopia condividono il codice "2fe".
     * @post aulaNuova.equals(aulaCopia) e aulaCopia.equals(aulaNuova) restituiscono entrambi true.
     */
    @Test
    public void testEqualsAuleDiverseConStessoCodice() {
        Aula aulaCopia = new Aula("2fe", "Aula 3", "E3", 2, 200, false, false);
        assertEquals(aulaNuova, aulaCopia);
        assertEquals(aulaCopia, aulaNuova);
    }

    /**
     * @brief Verifica la coerenza tra equals() e l'hash code del codice identificativo per due aule uguali.
     *
     * @pre  aulaNuova e aulaCopia hanno lo stesso codice "2fe".
     * @post Le due aule risultano uguali e l'hash code dei rispettivi codici coincide.
     */
    @Test
    public void testHashCodeCoerenteConEquals() {
        Aula aulaCopia = new Aula("2fe", "Aula 3", "E3", 2, 200, false, false);
        assertEquals(aulaNuova, aulaCopia);
        assertEquals(aulaNuova.getCodice().hashCode(), aulaCopia.getCodice().hashCode());
    }

    /**
     * @brief Verifica la consistenza deterministica dell'hash code su invocazioni successive.
     *
     * @pre  aulaNuova è inizializzata con un codice non null.
     * @post Due chiamate consecutive al calcolo dell'hash code restituiscono lo stesso intero.
     */
    @Test
    public void testHashCodeCoerente() {
        int primoHash = aulaNuova.getCodice().hashCode();
        int secondoHash = aulaNuova.getCodice().hashCode();
        assertEquals(primoHash, secondoHash);
    }
}