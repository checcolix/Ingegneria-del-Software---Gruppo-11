/**
 * @file OperatoreTest.java
 * @brief Definisce la suite di test di unità per la classe Operatore.
 *
 * Questo file contiene l'implementazione della classe di test OperatoreTest,
 * responsabile della verifica funzionale dei costruttori (nuova registrazione e
 * ricostruzione da persistenza), della generazione univoca del token account,
 * della modifica della password e del contratto dei metodi equals() e hashCode()
 * dell'entità Operatore.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.personetest;

import java.util.UUID;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi dell'entità Operatore.
 *
 * La classe OperatoreTest istanzia oggetti Operatore sia in modalità di nuova
 * registrazione (con generazione automatica di UUID) sia in modalità di
 * ricostruzione con token preesistente, accertando la corretta gestione degli
 * attributi e la coerenza del contratto di uguaglianza e hash code.
 *
 * @see Operatore
 * @see UUID
 */
public class OperatoreTest {
    private Operatore operatoreNuovo;
    private Operatore operatoreRicostruito;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia due oggetti Operatore: operatoreNuovo tramite il costruttore per
     * nuove registrazioni e operatoreRicostruito tramite il costruttore completo
     * dotato di token account predefinito.
     *
     * @post operatoreNuovo e operatoreRicostruito sono inizializzati e pronti per il test.
     */
    @BeforeEach
    public void setUp() {
        operatoreNuovo = new Operatore("Alessio", "Bruno", "a.bruno@unisa.it", "Passwordabc");
        operatoreRicostruito = new Operatore("token-esistente-001", "Sebastiano", "Centore", "s.centore@unisa.it", "Passworddef");
    }

    /**
     * @brief Verifica l'inizializzazione degli attributi e la generazione di un token UUID valido per un nuovo operatore.
     *
     * Controlla che nome, cognome, email e password corrispondano ai valori passati
     * al costruttore di nuova registrazione e che il token generato automaticamente
     * non sia null né vuoto e rispetti il formato sintattico UUID.
     *
     * @pre  operatoreNuovo è istanziato con il costruttore a quattro parametri.
     * @post Tutti i getter restituiscono i valori attesi e UUID.fromString() non solleva eccezioni.
     */
    @Test
    public void testCostruttoreNuovaRegistrazione() {
        assertEquals("Alessio", operatoreNuovo.getNome());
        assertEquals("Bruno", operatoreNuovo.getCognome());
        assertEquals("a.bruno@unisa.it", operatoreNuovo.getEmail());
        assertEquals("Passwordabc", operatoreNuovo.getPassword());
        assertNotNull(operatoreNuovo.getTokenAccount());
        assertFalse(operatoreNuovo.getTokenAccount().isEmpty());
        // Verifica che il token generato sia un UUID sintatticamente valido
        assertDoesNotThrow(() -> UUID.fromString(operatoreNuovo.getTokenAccount()));
    }

    /**
     * @brief Verifica che la creazione di due nuovi operatori generi token account distinti.
     *
     * Istanzia un secondo oggetto Operatore tramite il costruttore di nuova
     * registrazione e accerta che il suo token account differisca da quello di
     * operatoreNuovo.
     *
     * @pre  operatoreNuovo è inizializzato.
     * @post operatoreNuovo.getTokenAccount() e altro.getTokenAccount() risultano diversi.
     */
    @Test
    public void testTokenUnivociPerNuoviOperatori() {
        Operatore altro = new Operatore("Alessio", "Bruno", "a.bruno2@unisa.it", "Passwordabc");
        assertNotEquals(operatoreNuovo.getTokenAccount(), altro.getTokenAccount());
    }

    /**
     * @brief Verifica l'inizializzazione completa tramite il costruttore di ricostruzione con token esplicito.
     *
     * Controlla che tutti gli attributi di operatoreRicostruito, incluso il token
     * account preesistente, corrispondano esattamente ai parametri forniti al costruttore.
     *
     * @pre  operatoreRicostruito è istanziato con token "token-esistente-001".
     * @post Tutti i metodi getter restituiscono i valori impostati in fase di costruzione.
     */
    @Test
    public void testCostruttoreRicostruzione() {
        assertEquals("token-esistente-001", operatoreRicostruito.getTokenAccount());
        assertEquals("Sebastiano", operatoreRicostruito.getNome());
        assertEquals("Centore", operatoreRicostruito.getCognome());
        assertEquals("s.centore@unisa.it", operatoreRicostruito.getEmail());
        assertEquals("Passworddef", operatoreRicostruito.getPassword());
    }

    /**
     * @brief Verifica l'aggiornamento della password dell'operatore tramite setPassword().
     *
     * @pre  operatoreNuovo è inizializzato con password "Passwordabc".
     * @post operatoreNuovo.getPassword() restituisce "nuova789".
     */
    @Test
    public void testSetPassword() {
        operatoreNuovo.setPassword("nuova789");
        assertEquals("nuova789", operatoreNuovo.getPassword());
    }

    /**
     * @brief Verifica la proprietà riflessiva di equals() confrontando un operatore con se stesso.
     *
     * @pre  operatoreNuovo non è null.
     * @post operatoreNuovo risulta uguale a se stesso.
     */
    @Test
    public void testEqualsStessoRiferimento() {
        assertEquals(operatoreNuovo, operatoreNuovo);
    }

    /**
     * @brief Verifica che equals() restituisca false nel confronto con null.
     *
     * @pre  operatoreNuovo non è null.
     * @post Il confronto di uguaglianza con null ha esito negativo.
     */
    @Test
    public void testEqualsConNull() {
        assertNotEquals(null, operatoreNuovo);
    }

    /**
     * @brief Verifica che equals() restituisca false nel confronto con un oggetto di tipo diverso.
     *
     * @pre  operatoreNuovo è un'istanza di Operatore.
     * @post Il confronto di uguaglianza con una String ha esito negativo.
     */
    @Test
    public void testEqualsConAltroTipo() {
        assertNotEquals("a.bruno@unisa.it", operatoreNuovo);
    }

    /**
     * @brief Verifica la proprietà simmetrica di equals() per due operatori con la stessa email.
     *
     * Crea una seconda istanza di Operatore con token e password differenti ma
     * con lo stesso indirizzo email di operatoreNuovo, accertando che equals()
     * restituisca true in entrambe le direzioni.
     *
     * @pre  operatoreNuovo e copia condividono l'email "a.bruno@unisa.it".
     * @post operatoreNuovo.equals(copia) e copia.equals(operatoreNuovo) restituiscono entrambi true.
     */
    @Test
    public void testEqualsConAltroOperatoreStessaEmail() {
        Operatore copia = new Operatore("altro-token", "Alessio", "Bruno", "a.bruno@unisa.it", "altraPassword");
        assertEquals(operatoreNuovo, copia);
        assertEquals(copia, operatoreNuovo);
    }

    /**
     * @brief Verifica che equals() restituisca false per due operatori con email diverse.
     *
     * @pre  operatoreNuovo e operatoreRicostruito hanno indirizzi email differenti.
     * @post I due operatori risultano diversi secondo equals().
     */
    @Test
    public void testEqualsConEmailDiversa() {
        assertNotEquals(operatoreNuovo, operatoreRicostruito);
    }

    /**
     * @brief Verifica la coerenza tra equals() e hashCode() per due operatori uguali.
     *
     * @pre  operatoreNuovo e copia hanno la stessa email "a.bruno@unisa.it".
     * @post I due operatori risultano uguali secondo equals() e producono lo stesso valore hashCode().
     */
    @Test
    public void testHashCodeCoerenteConEquals() {
        Operatore copia = new Operatore("altro-token", "Alessio", "Bruno", "a.bruno@unisa.it", "altraPassword");
        assertEquals(operatoreNuovo, copia);
        assertEquals(operatoreNuovo.hashCode(), copia.hashCode());
    }

    /**
     * @brief Verifica la consistenza deterministica dell'hash code su invocazioni successive.
     *
     * @pre  operatoreNuovo è inizializzato con un token account non null.
     * @post Due chiamate consecutive al calcolo dell'hash code restituiscono lo stesso intero.
     */
    @Test
    public void testHashCodeCoerente() {
        int primoHash = operatoreNuovo.getTokenAccount().hashCode();
        int secondoHash = operatoreNuovo.getTokenAccount().hashCode();
        assertEquals(primoHash, secondoHash);
    }
}