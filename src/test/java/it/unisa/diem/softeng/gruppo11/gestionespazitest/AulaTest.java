package it.unisa.diem.softeng.gruppo11.gestionespazitest;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;

public class AulaTest {
    private Aula aulaNuova;
    private Aula aulaRicostruita;

    @BeforeEach
    public void setUp() {
        aulaNuova = new Aula("2fe", "Aula 1", "E2", 1, 150, true, true);
        aulaRicostruita = new Aula("2fe", "Aula 2", "F4", 25, 200, false, true);
    }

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

    @Test
    public void testSetCodice() {
        aulaNuova.setCodice("3gh");
        assertEquals("3gh", aulaNuova.getCodice());
    }

    @Test
    public void testSetNome() {
        aulaNuova.setNome("Aula 3");
        assertEquals("Aula 3", aulaNuova.getNome());
    }

    @Test
    public void testSetEdificio() {
        aulaNuova.setEdificio("E3");
        assertEquals("E3", aulaNuova.getEdificio());
    }

    @Test
    public void testSetPiano() {
        aulaNuova.setPiano(2);
        assertEquals(2, aulaNuova.getPiano());
    }

    @Test
    public void testSetCapienza() {
        aulaNuova.setCapienza(200);
        assertEquals(200, aulaNuova.getCapienza());
    }

    @Test
    public void testSetElettrificata() {
        aulaNuova.setElettrificata(false);
        assertEquals(false, aulaNuova.isElettrificata());
    }

    @Test
    public void testSetDisponibile() {
        aulaNuova.setDisponibile(false);
        assertEquals(false, aulaNuova.isDisponibile());
    }

    //AGGIUNGERE TEST PER equals()
    @Test
    public void testEqualsConNull() {
        assertNotEquals(null, aulaNuova);
    }

    @Test
    public void testEqualsConStessoOggetto() {
        assertEquals(aulaNuova, aulaNuova);
    }

    @Test
    public void testEqualsConOggettoDiverso() {
        assertNotEquals(aulaNuova, "Aula 1");
    }   

    @Test
    public void testEqualsConAuleDiverse() {
        Aula altraAula = new Aula("9zz", "Aula 2", "F4", 25, 200, false, true);
        assertNotEquals(aulaNuova, altraAula);
    }

    @Test
    public void testEqualsAuleDiverseConStessoCodice() {
        Aula aulaCopia = new Aula("2fe", "Aula 3", "E3", 2, 200, false, false);
        assertEquals(aulaNuova, aulaCopia);
        assertEquals(aulaCopia, aulaNuova);
    }

    @Test
    public void testHashCodeCoerenteConEquals() {
        Aula aulaCopia = new Aula("2fe", "Aula 3", "E3", 2, 200, false, false);
        assertEquals(aulaNuova, aulaCopia);
        assertEquals(aulaNuova.getCodice().hashCode(), aulaCopia.getCodice().hashCode());
    }

    @Test
    public void testHashCodeCoerente() {
        int primoHash = aulaNuova.getCodice().hashCode();
        int secondoHash = aulaNuova.getCodice().hashCode();
        assertEquals(primoHash, secondoHash);
    }

}
