/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.personetest;

import java.util.ArrayList;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
/**
 *
 * @author ALESSIO BRUNO
 */

public class DocenteTest {

    private Docente docente;

    @BeforeEach
    public void setUp() {
        docente = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
    }

    @Test
    public void testCostruttoreEGetter() {
        assertEquals("Paolo", docente.getNome());
        assertEquals("Bianchi", docente.getCognome());
        assertEquals("p.bruno@unisa.it", docente.getEmail());
        assertEquals("DIEM", docente.getDipartimento());
        assertNotNull(docente.getCorsiSostenuti());
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    @Test
    public void testSetDipartimento() {
        docente.setDipartimento("DIIN");
        assertEquals("DIIN", docente.getDipartimento());
    }

    @Test
    public void testSetCorsiSostenuti() {
        ArrayList<String> corsi = new ArrayList<>();
        corsi.add("Ingegneria del Software");
        corsi.add("Basi di Dati");

        docente.setCorsiSostenuti(corsi);
        assertEquals(2, docente.getCorsiSostenuti().size());
        assertTrue(docente.getCorsiSostenuti().contains("Ingegneria del Software"));
    }

    @Test
    public void testAddCorsoValido() {
        assertTrue(docente.addCorso("Fondamenti di Programmazione"));
        assertEquals(1, docente.getCorsiSostenuti().size());
        assertTrue(docente.getCorsiSostenuti().contains("Fondamenti di Programmazione"));
    }

    @Test
    public void testAddCorsoDuplicato() {
        assertTrue(docente.addCorso("Fondamenti di Programmazione"));
        assertFalse(docente.addCorso("Fondamenti di Programmazione"));
        assertEquals(1, docente.getCorsiSostenuti().size());
    }

    @Test
    public void testAddCorsoNull() {
        assertFalse(docente.addCorso(null));
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    @Test
    public void testRemoveCorsoPresente() {
        docente.addCorso("Sistemi Operativi");
        assertTrue(docente.removeCorso("Sistemi Operativi"));
        assertTrue(docente.getCorsiSostenuti().isEmpty());
    }

    @Test
    public void testRemoveCorsoAssente() {
        assertFalse(docente.removeCorso("Corso Inesistente"));
    }

    @Test
    public void testSetEmailLanciaEccezione() {
        assertThrows(IllegalStateException.class, () -> {
            docente.setEmail("nuova.email@unisa.it");
        });
        // Verifica che l'email originale non sia stata alterata
        assertEquals("p.bianchi@unisa.it", docente.getEmail());
    }
}
