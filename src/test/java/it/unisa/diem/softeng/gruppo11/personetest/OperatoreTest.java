package it.unisa.diem.softeng.gruppo11.personetest;

import java.util.UUID;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;

/**
 *
 * @author ALESSIO BRUNO
 */
public class OperatoreTest {
    private Operatore operatoreNuovo;
    private Operatore operatoreRicostruito;

    @BeforeEach
    public void setUp() {
        operatoreNuovo = new Operatore("Alessio", "Bruno", "a.bruno@unisa.it", "Passwordabc");
        operatoreRicostruito = new Operatore("token-esistente-001", "Sebastiano", "Centore", "s.centore@unisa.it", "Passworddef");
    }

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

    @Test
    public void testTokenUnivociPerNuoviOperatori() {
        Operatore altro = new Operatore("Alessio", "Bruno", "a.bruno2@unisa.it", "Passwordabc");
        assertNotEquals(operatoreNuovo.getTokenAccount(), altro.getTokenAccount());
    }

    @Test
    public void testCostruttoreRicostruzione() {
        assertEquals("token-esistente-001", operatoreRicostruito.getTokenAccount());
        assertEquals("Sebastiano", operatoreRicostruito.getNome());
        assertEquals("Centore", operatoreRicostruito.getCognome());
        assertEquals("s.centore@unisa.it", operatoreRicostruito.getEmail());
        assertEquals("Passworddef", operatoreRicostruito.getPassword());
    }

    @Test
    public void testSetPassword() {
        operatoreNuovo.setPassword("nuova789");
        assertEquals("nuova789", operatoreNuovo.getPassword());
    }

    @Test
    public void testEqualsStessoRiferimento() {
        assertEquals(operatoreNuovo, operatoreNuovo);
    }

    @Test
    public void testEqualsConNull() {
        assertNotEquals(null, operatoreNuovo);
    }

    @Test
    public void testEqualsConAltroTipo() {
        assertNotEquals("a.bruno@unisa.it", operatoreNuovo);
    }

    @Test
    public void testEqualsConAltroOperatoreStessaEmail() {
        Operatore copia = new Operatore("altro-token", "Alessio", "Bruno", "a.bruno@unisa.it", "altraPassword");
        assertEquals(operatoreNuovo, copia);
        assertEquals(copia, operatoreNuovo);
    }

    @Test
    public void testEqualsConEmailDiversa() {
        assertNotEquals(operatoreNuovo, operatoreRicostruito);
    }

    @Test
    public void testHashCodeCoerenteConEquals() {
        Operatore copia = new Operatore("altro-token", "Alessio", "Bruno", "a.bruno@unisa.it", "altraPassword");
        assertEquals(operatoreNuovo, copia);
        assertEquals(operatoreNuovo.getTokenAccount().hashCode(), copia.getTokenAccount().hashCode());
    }

    @Test
    public void testHashCodeCoerente() {
        int primoHash = operatoreNuovo.getTokenAccount().hashCode();
        int secondoHash = operatoreNuovo.getTokenAccount().hashCode();
        assertEquals(primoHash, secondoHash);
    }
}