/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.personetest;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
/**
 *
 * @author ALESSIO BRUNO
 */

public class PersonaTest {

    private Persona persona;

    // Sottoclasse concreta minima per testare la classe astratta Persona
    private static class PersonaStub extends Persona {
        public PersonaStub(String nome, String cognome, String email) {
            super(nome, cognome, email);
        }
    }

    // Seconda sottoclasse per verificare che getClass() != o.getClass() in equals()
    private static class AltraPersonaStub extends Persona {
        public AltraPersonaStub(String nome, String cognome, String email) {
            super(nome, cognome, email);
        }
    }

    @BeforeEach
    public void setUp() {
        persona = new PersonaStub("Mario", "Rossi", "m.rossi@unisa.it");
    }

    @Test
    public void testCostruttoreEGetter() {
        assertEquals("Mario", persona.getNome());
        assertEquals("Rossi", persona.getCognome());
        assertEquals("m.rossi@unisa.it", persona.getEmail());
    }

    @Test
    public void testSetNome() {
        persona.setNome("Luigi");
        assertEquals("Luigi", persona.getNome());
    }

    @Test
    public void testSetCognome() {
        persona.setCognome("Verdi");
        assertEquals("Verdi", persona.getCognome());
    }

    @Test
    public void testSetEmail() {
        persona.setEmail("l.verdi@unisa.it");
        assertEquals("l.verdi@unisa.it", persona.getEmail());
    }

    @Test
    public void testEqualsStessoOggetto() {
        assertTrue(persona.equals(persona));
    }

    @Test
    public void testEqualsNull() {
        assertFalse(persona.equals(null));
    }

    @Test
    public void testEqualsStessaClasseEStessaEmail() {
        Persona altra = new PersonaStub("NomeDiverso", "CognomeDiverso", "m.rossi@unisa.it");
        assertTrue(persona.equals(altra));
        assertEquals(persona.hashCode(), altra.hashCode());
    }

    @Test
    public void testEqualsEmailDiversa() {
        Persona altra = new PersonaStub("Mario", "Rossi", "altro@unisa.it");
        assertFalse(persona.equals(altra));
    }

    @Test
    public void testEqualsClasseDiversaConStessaEmail() {
        Persona altraClasse = new AltraPersonaStub("Mario", "Rossi", "m.rossi@unisa.it");
        assertFalse(persona.equals(altraClasse));
    }

    @Test
    public void testHashCodeConEmailNull() {
        Persona senzaEmail1 = new PersonaStub("Mario", "Rossi", null);
        Persona senzaEmail2 = new PersonaStub("Luigi", "Bianchi", null);
        assertTrue(senzaEmail1.equals(senzaEmail2));
        assertEquals(senzaEmail1.hashCode(), senzaEmail2.hashCode());
    }
}
